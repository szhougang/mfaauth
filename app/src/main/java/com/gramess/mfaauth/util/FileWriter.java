package com.gramess.mfaauth.util;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.util.Locale;

public final class FileWriter
{
    private FileWriter()
    {
        // 工具类，禁止实例化
    }

    /**
     * 在 MediaStore 的 Downloads 集合里插入一条记录，返回 Uri。
     * 插入后系统会自动分配文件名（同名会加 (1)），并确定保存路径。
     */
    public static Uri getDownloadUri(String fileName)
    {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, guessMimeType(fileName));
        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        ContentResolver resolver = AppContext.getContext().getContentResolver();
        return resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
    }

    /**
     * 删除半截文件：
     *   · MediaStore Uri → resolver.delete
     *   · file:// Uri    → file.delete
     */
    public static void delete(@Nullable Uri uri)
    {
        if(uri == null)
        {
            return;
        }

        try
        {
            if("file".equals(uri.getScheme()))
            {
                File file = new File(uri.getPath());
                // noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            else
            {
                AppContext.getContext().getContentResolver().delete(uri, null, null);
            }
        }
        catch(Exception ignored)
        {
        }
    }

    /**
     * 根据扩展名猜 MIME 类型（MediaStore 需要）
     */
    private static String guessMimeType(@NonNull String fileName)
    {
        String lower = fileName.toLowerCase(Locale.US);
        if(lower.endsWith(".apk"))
        {
            return "application/vnd.android.package-archive";
        }

        if(lower.endsWith(".zip"))
        {
            return "application/zip";
        }

        if(lower.endsWith(".pdf"))
        {
            return "application/pdf";
        }

        if(lower.endsWith(".png"))
        {
            return "image/png";
        }

        if(lower.endsWith(".jpg") || lower.endsWith(".jpeg"))
        {
            return "image/jpeg";
        }

        if(lower.endsWith(".gif"))
        {
            return "image/gif";
        }

        if(lower.endsWith(".mp3"))
        {
            return "audio/mpeg";
        }

        if(lower.endsWith(".mp4") || lower.endsWith(".m4a"))
        {
            return "video/mp4";
        }

        if(lower.endsWith(".aac"))
        {
            return "audio/aac";
        }

        if(lower.endsWith(".amr"))
        {
            return "audio/amr";
        }

        if(lower.endsWith(".txt"))
        {
            return "text/plain";
        }
        return "application/octet-stream";             // 兜底
    }
}
