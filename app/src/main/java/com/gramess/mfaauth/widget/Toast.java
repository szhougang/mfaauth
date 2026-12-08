package com.gramess.mfaauth.widget;

import android.app.Activity;
import android.app.Dialog;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.DialogToastBinding;
import com.gramess.mfaauth.listener.ClickListener;
import com.gramess.mfaauth.util.AppActivity;
import com.gramess.mfaauth.util.AppContext;

public final class Toast
{
    private final static String TAG = "Toast";

    // 计时器：到点后触发"淡出 → 关闭"
    private final static Runnable DISMISS_TASK = Toast::fadeOutAndDismiss;

    // 延迟重试的间隔：用于"Activity 切换空窗期"——详见 showInternal 注释
    private final static long RETRY_DELAY_MS = 150L;

    // 显示时长：2 秒。
    private final static long SHOW_DURATION = 2000L;

    // 当前正在显示的弹窗（null = 没有显示）
    private static Dialog dialog;

    // 弹窗里的文字控件
    private static TextView messageView;

    // 本次 Toast 消失后的回调（null = 本次没有回调）
    private static ClickListener dismissCallback;

    /**
     * 私有构造方法：工具类不允许 new
     */
    private Toast()
    {

    }


    /**
     * 显示 Toast，{@link #SHOW_DURATION} 毫秒后消失。
     *
     * @param text 提示文字
     */
    public static void show(@NonNull String text)
    {
        show(text, null);
    }

    /**
     * 显示 Toast，{@link #SHOW_DURATION} 毫秒后消失，文字来自 strings.xml。
     */
    public static void show(@StringRes int resId)
    {
        show(AppContext.getString(resId), null);
    }

    /**
     * 显示 Toast，并在消失后回调。
     *
     * @param text     提示文字
     * @param callback 消失后的回调，可为 null
     */
    public static void show(@NonNull String text, @Nullable ClickListener callback)
    {
        // 子线程调用 → 投递回主线程再显示
        AppContext.runOnUiThread(() -> showInternal(text, callback));
    }

    /**
     * 显示 Toast，文字来自 strings.xml，并在消失后回调。
     *
     * @param resId    字符串资源 id
     * @param callback 消失后的回调，可为 null
     */
    public static void show(@StringRes int resId, @Nullable ClickListener callback)
    {
        show(AppContext.getString(resId), callback);
    }


    // ==================== 内部实现 ====================

    /**
     * show() 的真正执行体（已在主线程）
     */
    private static void showInternal(@NonNull String text, @Nullable ClickListener callback)
    {
        Activity activity = AppActivity.getCurrentActivity();

        // 没有可用 Activity → 延迟重试一次
        // 为什么会遇到这种情况？常见场景：ZXing 的 CaptureActivity 被销毁后、我们自己的
        // MainActivity 还没走到 onResume 时，ActivityResult 回调就已经触发了，
        // 此时 currentActivity 已经被 onDestroyed 清成 null。
        // 延迟 150ms 后 MainActivity 通常已经 onResume，currentActivity 就指回来了。
        if(activity == null || activity.isFinishing() || activity.isDestroyed())
        {
            Log.w(TAG, "当前没有可用的前台页面，延迟 " + RETRY_DELAY_MS + "ms 重试");
            AppContext.postDelayed(() -> {
                Activity retry = AppActivity.getCurrentActivity();
                if(retry == null || retry.isFinishing() || retry.isDestroyed())
                {
                    Log.w(TAG, "重试后仍无可用前台页面，本次 show 被丢弃");
                    // Toast 根本没显示出来，但它"不会出现了"这件事已经确定，
                    // 仍要回调，否则调用方（如"提示后跳转"）会永远卡住
                    runCallback(callback);
                    return;
                }
                showNow(retry, text, callback);
            }, RETRY_DELAY_MS);
            return;
        }

        showNow(activity, text, callback);
    }

    /**
     * 真正把 Toast 显示到指定 Activity 上（拆出来便于"延迟重试"复用）
     */
    private static void showNow(@NonNull Activity activity, @NonNull String text, @Nullable ClickListener callback)
    {
        // 正在显示 → 立刻关掉旧的（"新顶旧"，不排队），再显示新的。
        // 注意顺序：必须先 dismiss 再赋新回调，否则旧回调会被新回调覆盖而永远不触发
        if(dialog != null && dialog.isShowing())
        {
            dismissImmediately();
        }

        try
        {
            createDialog(activity);                       // 创建（或复用）弹窗
            messageView.setText(text);                    // 填文字
            dismissCallback = callback;                   // 记录本次回调

            // 淡入：从全透明 → 不透明，200ms
            View content = messageView;
            content.setAlpha(0f);
            dialog.show();
            content.animate().alpha(1f).setDuration(200).start();

            // 撤掉上一次可能还没执行的关闭任务，重新计时
            AppContext.cancel(DISMISS_TASK);
            AppContext.postDelayed(DISMISS_TASK, SHOW_DURATION);
        }
        catch(Exception e)
        {
            // 极端情况：Activity 恰好正在销毁，show() 抛异常 → 兜底清理，不让 App 崩。
            // dismissImmediately 内部会触发回调，调用方不会卡住
            Log.e(TAG, "Toast 显示失败", e);
            dismissImmediately();
        }
    }

    /**
     * 创建弹窗（首次显示时执行，之后复用同一个实例）
     */
    private static void createDialog(@NonNull Activity activity)
    {
        if(dialog != null)
        {
            return;
        }

        dialog = new Dialog(activity, R.style.Theme_MFAAuth_ToastDialog);

        DialogToastBinding binding = DialogToastBinding.inflate(activity.getLayoutInflater());
        messageView = binding.tvToastMessage;
        dialog.setContentView(binding.getRoot());

        // 限制最大宽度 = 屏幕宽 - 左右各 48dp，长文案换行而不是横向铺满
        int maxWidth = activity.getResources().getDisplayMetrics().widthPixels - AppContext.dp2px(48);
        messageView.setMaxWidth(maxWidth);

        // Toast 的关键配置：既不能被返回键取消、也不能点外部取消（它本来就不拦点击）
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        // 【点击穿透】的核心：给 Dialog 的窗口加这三个 flag
        //   FLAG_NOT_TOUCHABLE    → 窗口区域内的触摸事件全部穿透给底下的页面
        //   FLAG_NOT_FOCUSABLE    → 不抢焦点（不弹软键盘、不影响底层输入）
        //   FLAG_NOT_TOUCH_MODAL  → 不把窗口外的事件也拦截掉
        //   FLAG_ALT_FOCUSABLE_IM → 允许将输入法焦点交还给底层窗口
        // 有了它们，Toast 显示期间用户照常操作页面 —— 这是与 Loading 最大的区别
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM;
        dialog.getWindow().setAttributes(params);
    }

    /**
     * 淡出动画结束后真正关闭窗口
     */
    private static void fadeOutAndDismiss()
    {
        if(dialog == null || !dialog.isShowing() || messageView == null)
        {
            // 已经没在显示了，但回调还没派发（如页面销毁导致弹窗被系统关闭），
            // 这里补发一次，保证每个 show 的回调都有终点
            runCallback(dismissCallback);
            dismissCallback = null;
            return;
        }

        // 淡出：不透明 → 全透明，200ms，动画结束时关掉弹窗
        messageView.animate().alpha(0f).setDuration(200).withEndAction(Toast::dismissImmediately).start();
    }

    /**
     * 立即关闭并清理状态（不走动画）
     * <p>
     * 所有关闭路径（自然消失 / 被新 Toast 顶掉 / 显示失败）最终都汇到这里，
     * 回调统一在此派发并清空，因此不会重复触发。
     */
    private static void dismissImmediately()
    {
        AppContext.cancel(DISMISS_TASK);       // 防止关闭后又触发关闭
        if(dialog != null)
        {
            try
            {
                dialog.dismiss();                         // dismiss 内部自带"没在显示就跳过"
            }
            catch(Exception e)
            {
                // 页面恰好已销毁时会抛异常，忽略即可
                Log.w(TAG, "Toast 关闭失败（页面可能已销毁）", e);
            }
            dialog = null;
        }
        messageView = null;

        // 先取走再清空：回调里若又调用 Toast.show()，新回调不会被这里误清
        ClickListener callback = dismissCallback;
        dismissCallback = null;
        runCallback(callback);
    }

    /**
     * 安全执行回调：隔离调用方抛出的异常，避免把 Toast 自身的清理流程打断
     */
    private static void runCallback(@Nullable ClickListener callback)
    {
        if(callback == null)
        {
            return;
        }

        try
        {
            callback.click();
        }
        catch(Exception e)
        {
            Log.e(TAG, "Toast 消失回调执行异常", e);
        }
    }
}
