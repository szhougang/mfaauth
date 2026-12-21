package com.gramess.mfaauth.util;

import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;

public final class FileReader
{
    private FileReader()
    {
        // 工具类，禁止实例化
    }

    /**
     * 获取字符串文件内容
     *
     * @param file
     * @return
     */
    public static String read(File file)
    {
        try
        {
            return read(new FileInputStream(file), StandardCharsets.UTF_8);
        }
        catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取字符串文件内容
     *
     * @param stream
     * @param charset
     * @return
     */
    public static String read(InputStream stream, Charset charset)
    {
        return new String(readAllBytes(stream), charset);
    }

    /**
     * 获取文件内容
     *
     * @param file
     * @return
     */
    public static byte[] readAllBytes(@NonNull File file)
    {
        try
        {
            return Files.readAllBytes(file.toPath());
        }
        catch(Exception e)
        {
            throw new RuntimeException("读取文件内容出错", e);
        }
    }

    /**
     * 获取文件内容
     *
     * @param uri
     * @return
     */
    public static byte[] readAllBytes(@NonNull Uri uri)
    {
        try(InputStream in = AppActivity.getCurrentActivity().getContentResolver().openInputStream(uri); ByteArrayOutputStream out = new ByteArrayOutputStream())
        {
            if(in == null)
            {
                throw new IOException("Unable to open uri");
            }

            byte[] buffer = new byte[8192];
            int len;
            while((len = in.read(buffer)) != -1)
            {
                out.write(buffer, 0, len);
            }
            return out.toByteArray();
        }
        catch(Exception e)
        {
            throw new RuntimeException("读取文件内容出错", e);
        }
    }

    /**
     * 获取文件内容
     *
     * @param stream
     * @return byte
     */
    public static byte[] readAllBytes(InputStream stream)
    {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try
        {
            // 一次读多个字节
            byte[] buffer = new byte[4096];
            // 读入多个字节到字节数组中，size为一次读入的字节数
            int len = 0;
            while((len = stream.read(buffer)) != -1)
            {
                outputStream.write(buffer, 0, len);
            }
        }
        catch(Exception e)
        {
            throw new RuntimeException("读取文件内容出错", e);
        }
        finally
        {
            StreamUtil.close(stream);
        }

        return outputStream.toByteArray();
    }

    /**
     * 获取文件名
     *
     * @param uri
     * @return
     */
    public static String resolveFileName(@NonNull Uri uri)
    {
        try(Cursor cursor = AppActivity.getCurrentActivity().getContentResolver().query(uri, null, null, null, null))
        {
            if(cursor != null && cursor.moveToFirst())
            {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if(index >= 0)
                {
                    return cursor.getString(index);
                }
            }
        }
        catch(Exception ignored)
        {
            // 查不到就用 Uri 末段作为文件名
        }
        return uri.getLastPathSegment();
    }

    /**
     * 决定文件叫什么。优先级：
     * 1. Content-Disposition: filename*=UTF-8''xxx
     * 2. Content-Disposition: filename="xxx"
     * 3. URL 的最后一段
     * 4. download_时间戳 兜底
     */
    @NonNull
    public static String resolveFileName(String disposition, @NonNull String finalUrl)
    {
        if(disposition != null && !disposition.isEmpty())
        {
            String name = parseRfc5987(disposition);
            if(name == null)
            {
                name = parseLegacyFileName(disposition);
            }
            if(name != null && !name.trim().isEmpty())
            {
                return sanitize(name);
            }
        }

        String path = Uri.parse(finalUrl).getPath();
        if(path != null)
        {
            int slash = path.lastIndexOf('/');
            String segment = slash >= 0 ? path.substring(slash + 1) : path;
            if(!segment.trim().isEmpty())
            {
                try
                {
                    segment = URLDecoder.decode(segment, "UTF-8");
                }
                catch(Exception ignored)
                {
                }
                return sanitize(segment);
            }
        }

        return String.format(Locale.getDefault(), "download_%d.tmp", System.currentTimeMillis());
    }

    /**
     * 解析新标准：filename*=UTF-8''%E6%8A%A5.pdf
     */
    @Nullable
    private static String parseRfc5987(@NonNull String disposition)
    {
        int idx = disposition.indexOf("filename*=");
        if(idx < 0)
        {
            return null;
        }
        String value = disposition.substring(idx + "filename*=".length()).trim();
        int quote = value.indexOf('\'');
        if(quote < 0)
        {
            return null;
        }
        int quote2 = value.indexOf('\'', quote + 1);
        if(quote2 < 0)
        {
            return null;
        }
        String encoded = value.substring(quote2 + 1);
        try
        {
            return URLDecoder.decode(encoded, StandardCharsets.UTF_8.name());
        }
        catch(Exception e)
        {
            return null;
        }
    }

    /**
     * 解析旧标准：filename="xxx" 或 filename=xxx
     */
    @Nullable
    private static String parseLegacyFileName(@NonNull String disposition)
    {
        int idx = disposition.indexOf("filename=");
        if(idx >= 2 && disposition.charAt(idx - 1) == '*')
        {
            idx = disposition.indexOf("filename=", idx + 1);
        }
        if(idx < 0)
        {
            return null;
        }
        String value = disposition.substring(idx + "filename=".length()).trim();
        if(value.isEmpty())
        {
            return null;
        }
        if(value.charAt(0) == '"' || value.charAt(0) == '\'')
        {
            char quote = value.charAt(0);
            int end = value.indexOf(quote, 1);
            return end > 1 ? value.substring(1, end) : value.substring(1);
        }
        int semi = value.indexOf(';');
        return semi >= 0 ? value.substring(0, semi).trim() : value;
    }

    /**
     * 清理文件名里的危险字符（防路径穿越）
     */
    @NonNull
    private static String sanitize(@NonNull String name)
    {
        String cleaned = name.replaceAll("[/\\\\:\\*\\?\"<>\\|\\x00-\\x1f]", "_").trim();
        cleaned = cleaned.replaceAll("^[. ]+|[. ]+$", "");
        if(cleaned.isEmpty())
        {
            cleaned = "download_" + System.currentTimeMillis() + ".tmp";
        }
        if(cleaned.length() > 200)
        {
            cleaned = cleaned.substring(0, 200);
        }
        return cleaned;
    }
}
