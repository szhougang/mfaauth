package com.gramess.mfaauth.util;                       // util 包：通用工具类

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;                     // 非空注解

import com.gramess.mfaauth.R;

import java.io.InputStream;                             // 文件输入流
import java.io.OutputStream;                            // 输出流（MediaStore 用）
import java.net.HttpURLConnection;                      // HTTP 客户端（系统自带，不用加依赖）
import java.net.URL;                                    // URL 地址
import java.util.concurrent.ExecutorService;            // 线程池
import java.util.concurrent.Executors;                  // 线程池工厂
import java.util.concurrent.atomic.AtomicBoolean;       // 原子布尔（多线程安全的"是否已取消"标记）

/**
 * 【文件下载工具类】—— 传入一个 URL，把文件下载到【公共 Download 目录】。
 * <p>
 * ==================== 一、它能做什么？====================
 * 1. 传入 URL 下载任意文件（apk / zip / 图片 / 文档……）
 * 2. 文件名自动取 HTTP 响应头 Content-Disposition 里的名字
 * 3. 下载过程回调进度（百分比 / 已下载字节 / 总字节）
 * 4. 支持取消正在进行的下载
 * 5. 自动跟随 HTTP 重定向（3xx 由 HttpURLConnection 内部处理）
 * <p>
 * ==================== 二、文件存到哪？====================
 * 公共 Download 目录：/storage/emulated/0/Download/
 * 用户能在文件管理器里看到。
 * <p>
 * 存储方式：用 MediaStore 写入，免存储权限。
 * <p>
 * ==================== 三、为什么用 HttpURLConnection？====================
 * 系统自带、零依赖，下载场景足够用。
 * <p>
 * ==================== 四、线程模型 =====================
 * 下载在后台线程池执行；三个回调统一投递到主线程，调用方可以直接更新 UI。
 */
public final class FileDownloader
{
    private final static String TAG = "FileDownloader";

    // 下载线程池：懒加载创建。两个下载可以并行。
    private static volatile ExecutorService executor;

    // 下载缓冲区：每次从网络读 8KB
    private final static int BUFFER_SIZE = 8 * 1024;

    private FileDownloader()
    {
        // 工具类，禁止实例化
    }

    // ==================== 对外 API ====================

    /**
     * 下载一个文件到公共 Download 目录。
     *
     * @param url      文件的下载地址（http/https）
     * @param callback 进度/成功/失败回调（都在主线程执行，可直接更新 UI）
     * @return 下载任务句柄，可调 cancel() 取消下载
     */
    @NonNull
    public static DownloadTask download(@NonNull String url, @NonNull Callback callback)
    {
        DownloadTask task = new DownloadTask();
        executor().execute(() -> doDownload(url, callback, task));
        return task;
    }

    // ==================== 内部实现 ====================

    /**
     * 拿线程池（双重检查锁的懒加载单例）
     */
    private static ExecutorService executor()
    {
        ExecutorService pool = executor;
        if(pool == null)
        {
            synchronized(FileDownloader.class)
            {
                pool = executor;
                if(pool == null)
                {
                    pool = Executors.newFixedThreadPool(2);  // 最多 2 个下载并行
                    executor = pool;
                }
            }
        }
        return pool;
    }

    /**
     * 下载的真正执行体（已在后台线程）。
     */
    private static void doDownload(@NonNull String urlStr, @NonNull Callback callback, @NonNull DownloadTask task)
    {
        HttpURLConnection conn = null;
        Uri resultUri = null;                             // 最终文件的 Uri（用于失败时删除）
        try
        {
            // ---------- 第 1 步：建连接（自动跟随重定向） ----------
            if(task.isCancelled())
            {
                notifyCancelled(callback);
                return;
            }

            // 先看系统网络状态：没网就不用白跑一趟超时
            if(!NetworkUtil.isAvailable())
            {
                throw new RuntimeException(AppContext.getString(R.string.msg_err_no_network));
            }

            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(15_000);
            conn.setReadTimeout(20_000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");

            int code = conn.getResponseCode();
            if(code != HttpURLConnection.HTTP_OK)
            {
                throw new RuntimeException(AppContext.getString(R.string.msg_err_server_format, code));
            }

            if(task.isCancelled())
            {
                notifyCancelled(callback);
                return;
            }

            // 自动跳转后，真实地址（可能已被重定向）用于解析文件名
            String finalUrl = conn.getURL().toString();

            // ---------- 第 2 步：解析文件名 ----------
            String fileName = FileReader.resolveFileName(conn.getHeaderField("Content-Disposition"), finalUrl);

            // ---------- 第 3 步：准备输出（公共 Download） ----------
            Context context = AppContext.getContextOrNull();
            if(context == null)
            {
                throw new RuntimeException(AppContext.getString(R.string.msg_err_storage));
            }

            resultUri = FileWriter.getDownloadUri(fileName);
            OutputStream out = context.getContentResolver().openOutputStream(resultUri);;

            // ---------- 第 4 步：边读边写 ----------
            long total = conn.getContentLengthLong();  // 总字节数；未知时 -1
            long downloaded = 0;
            long lastNotifiedBytes = 0;                // 上次通知时的已下载字节数
            int lastNotifiedPercent = -1;              // 上次通知的百分比

            try(InputStream in = conn.getInputStream())
            {
                byte[] buffer = new byte[BUFFER_SIZE];
                int len;
                while((len = in.read(buffer)) != -1)
                {
                    if(task.isCancelled())
                    {
                        out.close();
                        FileWriter.delete(resultUri);
                        notifyCancelled(callback);
                        return;
                    }
                    out.write(buffer, 0, len);
                    downloaded += len;

                    // 当前百分比（总大小未知时为 -1）
                    int percent = total > 0 ? (int) (downloaded * 100 / total) : -1;

                    // 两个条件满足任一就通知
                    boolean percentChanged = (percent >= 0 && percent != lastNotifiedPercent);
                    boolean bytesEnough = (downloaded - lastNotifiedBytes >= 64 * 1024);
                    if(percentChanged || bytesEnough)
                    {
                        lastNotifiedPercent = percent;
                        lastNotifiedBytes = downloaded;
                        postProgress(callback, percent, downloaded, total);
                    }
                }
            }
            finally
            {
                try { out.close(); } catch(Exception ignored) {}
            }

            // ---------- 第 5 步：收尾 ----------
            if(lastNotifiedPercent != 100)
            {
                postProgress(callback, 100, downloaded, downloaded);
            }

            if(task.isCancelled())
            {
                FileWriter.delete(resultUri);
                notifyCancelled(callback);
                return;
            }

            final Uri uri = resultUri;
            callback.success(uri);
            Logger.info(TAG, "下载完成：{}（{}KB）", uri, downloaded / 1024);
        }
        catch(Exception e)
        {
            Logger.error(TAG, "下载失败：{}", e, urlStr);

            // 失败时删掉半截文件
            if(resultUri != null)
            {
                FileWriter.delete(resultUri);
            }

            callback.error(ExceptionHandler.describeError(e));
        }
        finally
        {
            if(conn != null)
            {
                conn.disconnect();
            }
        }
    }

    /**
     * 进度回调（投递到主线程）
     */
    private static void postProgress(@NonNull Callback cb, int percent, long downloaded, long total)
    {
        cb.progress(percent, downloaded, total);
    }

    /**
     * 取消回调（投递到主线程）
     */
    private static void notifyCancelled(@NonNull Callback callback)
    {
        callback.error(AppContext.getString(R.string.msg_download_cancelled));
    }

    // ==================== 回调接口 ====================

    /**
     * 下载回调。三个方法都在【主线程】执行，可以直接更新 UI。
     */
    public interface Callback
    {
        /**
         * 下载进度。
         *
         * @param percent    百分比 0~100；服务器没给文件总长时为 -1
         * @param downloaded 已下载字节数
         * @param total      文件总字节数；未知时为 -1
         */
        void progress(int percent, long downloaded, long total);

        /**
         * 下载成功。
         *
         * @param uri 下载好的文件 Uri（MediaStore 的 content:// Uri）。
         *            想要文件名用 uri.getLastPathSegment()，
         *            想读取内容用 ContentResolver.openInputStream(uri)
         */
        void success(@NonNull Uri uri);

        /**
         * 下载失败（网络错误、HTTP 非 200、用户取消……）。
         *
         * @param message 失败原因（已转成可读文案）
         */
        void error(@NonNull String message);
    }

    /**
     * 下载任务句柄：持有它可以在下载完成前取消。
     */
    public static class DownloadTask
    {
        private final AtomicBoolean cancelled = new AtomicBoolean(false);

        /**
         * 取消下载：正在下载的会删掉半截文件并回调 error("已取消")。
         */
        public void cancel()
        {
            cancelled.set(true);
        }

        /**
         * 是否已取消
         */
        boolean isCancelled()
        {
            return cancelled.get();
        }
    }
}
