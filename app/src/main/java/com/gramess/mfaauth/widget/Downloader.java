package com.gramess.mfaauth.widget;

import android.app.Activity;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.DialogProgressBinding;
import com.gramess.mfaauth.util.AppActivity;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.FileDownloader;
import com.gramess.mfaauth.util.Logger;
import com.gramess.mfaauth.util.StringUtil;

/**
 * 【下载进度弹窗】显示下载进度 + 下载文件 + 回调结果。
 * <p>
 * 只负责"下载 + 进度提示"，下载完成后不自动处理，由调用方在
 * {@link Callback#success(Uri)} 里决定后续操作（如安装 APK、保存路径等）。
 * <p>
 * 用法：
 * <pre>
 * Downloader.start(this, "正在下载更新", url, new Downloader.Callback() {
 *     &#64;Override
 *     public void success(Uri uri) {
 *         ApkInstaller.install(uri);
 *     }
 *
 *     &#64;Override
 *     public void error(String message) {
 *         // 失败处理
 *     }
 * });
 * </pre>
 */
public final class Downloader
{
    private Downloader()
    {
        // 工具类，禁止实例化
    }

    /**
     * 开始下载并显示进度弹窗。
     *
     * @param url      下载地址
     * @param callback 下载结果回调
     */
    public static void start(@NonNull Activity activity, @NonNull String url, @NonNull Callback callback)
    {
        start(activity, activity.getString(R.string.dialog_downloading), url, callback);
    }

    /**
     * 开始下载并显示进度弹窗。
     *
     * @param activity 宿主 Activity
     * @param title    弹窗标题（如"正在下载更新"）
     * @param url      下载地址
     * @param callback 下载结果回调
     */
    public static void start(@NonNull Activity activity, @NonNull String title, @NonNull String url, @NonNull Callback callback)
    {
        Logger.info("{}", "3");
        if(activity.isFinishing() || activity.isDestroyed())
        {
            Logger.warn("{}", "isFinishing");
            return;
        }


        DownloadDialog dialog = new DownloadDialog(activity, title);
        dialog.show();

        FileDownloader.download(url, new FileDownloader.Callback() {
            @Override
            public void progress(int percent, long downloaded, long total)
            {
                AppContext.runOnUiThread(() -> dialog.updateProgress(percent, downloaded, total));
            }

            @Override
            public void success(@NonNull Uri uri)
            {
                AppContext.runOnUiThread(() -> {
                    dialog.dismiss();

                    if(activity.isFinishing() || activity.isDestroyed())
                    {
                        return;
                    }

                    callback.success(uri);
                });
            }

            @Override
            public void error(@NonNull String message)
            {
                AppContext.runOnUiThread(() -> {
                    dialog.dismiss();

                    if(activity.isFinishing() || activity.isDestroyed())
                    {
                        return;
                    }

                    callback.error(message);
                });
            }
        });
    }

    /**
     * 下载结果回调
     */
    public interface Callback
    {
        void success(@NonNull Uri uri);

        void error(@NonNull String message);
    }

    // ==================== 内部进度弹窗 ====================

    private static class DownloadDialog
    {
        private final Activity activity;
        private final String title;
        private AlertDialog dialog;
        private DialogProgressBinding binding;

        DownloadDialog(Activity activity, @NonNull String title)
        {
            this.activity = activity;
            this.title = title;
        }

        void show()
        {
            if(activity.isFinishing() || activity.isDestroyed())
            {
                return;
            }

            binding = DialogProgressBinding.inflate(activity.getLayoutInflater());

            // 设置标题（标题为空时用默认）
            binding.tvTitle.setText(title);

            dialog = new AlertDialog.Builder(activity).setView(binding.getRoot()).setCancelable(false).create();
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
        }

        void updateProgress(int percent, long downloaded, long total)
        {
            if(binding == null || dialog == null || !dialog.isShowing())
            {
                return;
            }

            int progress = Math.max(percent, 0);
            binding.progressBar.setProgress(progress, true);

            String text = total > 0
                    ? activity.getString(R.string.progress_format,
                    progress,
                    StringUtil.formatSize(downloaded),
                    StringUtil.formatSize(total))
                    : activity.getString(R.string.progress_unknown_format,
                    progress,
                    StringUtil.formatSize(downloaded));
            binding.tvProgress.setText(text);
        }

        void dismiss()
        {
            if(dialog != null && dialog.isShowing())
            {
                dialog.dismiss();
            }
            dialog = null;
            binding = null;
        }
    }
}
