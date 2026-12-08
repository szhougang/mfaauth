package com.gramess.mfaauth.widget;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.listener.ClickListener;
import com.gramess.mfaauth.util.AppActivity;
import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.Logger;

/**
 * 【对话框工具类】统一封装 AlertDialog 的常用用法。
 * <p>
 * 特点：
 *   · 默认点击外部不消失（setCanceledOnTouchOutside(false)）
 *   · 提供"确认/取消""仅确认""仅提示"等常用方法
 *   · 回调统一，避免每处都写 Builder 链
 * <p>
 * 用法：
 * <pre>
 * // 1. 确认弹窗
 * Dialog.confirm(context, "标题", "内容",
 *         () -> { 确认逻辑 });
 *
 * // 2. 仅提示
 * Dialog.alert(context, "标题", "内容");
 *
 * // 3. 自定义
 * Dialog.custom(context, builder -> {
 *     builder.setTitle("标题")
 *            .setMessage("内容")
 *            .setPositiveButton("确定", (d, w) -> { ... });
 * });
 * </pre>
 */
public final class Dialog
{
    private Dialog()
    {
        // 工具类，禁止实例化
    }


    /** 自定义配置回调 */
    public interface BuilderConfigurator
    {
        void configure(AlertDialog.Builder builder);
    }

    // ==================== Context 解析 ====================

    /**
     * 取一个能弹 AlertDialog 的 Context。
     * <p>
     * 【为什么不能用 AppContext.getContext()？】
     * 那是 Application Context，它没有 Activity 的窗口与主题信息。
     * {@link AlertDialog} 内部要 {@code Theme.AppCompat} 才能创建 SubDecor，
     * 而 Application 的主题只是清单里 application 节点的 theme（且不带窗口），
     * 于是 {@code AppCompatDelegateImpl.createSubDecor} 直接抛：
     * <pre>
     * IllegalStateException: You need to use a Theme.AppCompat theme (or descendant) with this activity.
     * </pre>
     * 注意异常文案里说的是 "with this activity" —— 它需要的是 Activity。
     * <p>
     * 因此这里优先取当前前台 Activity；确实没有（App 在后台、或已销毁）时
     * 退化为 Application Context，至少让调用方拿到对象而不是崩溃，
     * 但那种情况下 show() 仍可能失败，所以 {@link #show(AlertDialog.Builder, boolean)} 里做了保护。
     *
     * @return 优先返回 Activity，取不到时返回 Application Context，永不为 null
     */
    @NonNull
    private static Context resolveContext()
    {
        Activity activity = AppActivity.getCurrentActivity();
        return activity != null ? activity : AppContext.getContext();
    }

    /**
     * 取 Activity 形式的 Context，取不到返回 null。
     * <p>
     * 用于 {@link #show} 里判断"到底能不能弹"——只有拿到 Activity 才有窗口可依附。
     */
    @Nullable
    private static Activity resolveActivity()
    {
        return AppActivity.getCurrentActivity();
    }


    /** 确认弹窗（无标题） */
    public static AlertDialog confirm(String messageRes, @NonNull ClickListener listener)
    {
        return confirm(messageRes, null, listener);
    }

    /**
     * 确认弹窗（无标题 + 自定义确认按钮文字）
     *
     * @param messageRes  正文
     * @param confirmText 确认按钮文字（0 表示用默认"确定"）
     * @param listener    点确认后的回调
     */
    public static AlertDialog confirm(String messageRes, String confirmText, @NonNull ClickListener listener)
    {
        return confirm(messageRes, confirmText, null, listener);
    }

    /**
     * 确认弹窗（无标题 + 自定义确认按钮文字）
     *
     * @param messageRes  正文
     * @param confirmText 确认按钮文字（null 表示用默认"确定"）
     * @param cancelText  取消按钮文字（null 表示用默认"取消"）
     * @param listener    点确认后的回调
     */
    public static AlertDialog confirm(String messageRes, String confirmText, String cancelText, @NonNull ClickListener listener)
    {
        return confirm(null, messageRes, confirmText, cancelText, listener);
    }

    /**
     * 确认弹窗：有"取消"和"确认"两个按钮。
     * 默认点外部不消失。
     */
    public static AlertDialog confirm(String titleRes, String messageRes, String confirmText, String cancelText, @NonNull ClickListener listener)
    {
        return confirm(titleRes, messageRes, confirmText, cancelText, listener, null);
    }

    /**
     * 确认弹窗：有"取消"和"确认"两个按钮。
     * 默认点外部不消失。
     */
    public static AlertDialog confirm(String titleRes, String messageRes, String confirmText, String cancelText, @NonNull ClickListener confirmListener, ClickListener cancelListener)
    {
        Context context = resolveContext();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        if(titleRes != null)
        {
            builder.setTitle(titleRes);
        }
        builder.setMessage(messageRes);

        String confirm = confirmText != null ? confirmText : context.getString(R.string.action_confirm);
        String cancel = cancelText != null ? cancelText : context.getString(R.string.action_cancel);

        builder.setPositiveButton(confirm, (d, w) -> confirmListener.click());
        builder.setNegativeButton(cancel, cancelListener == null ? null : (d, w) -> cancelListener.click());

        return show(builder);
    }

    /** 仅提示：只有一个"确定"按钮 */
    public static AlertDialog alert(@StringRes int titleRes, @StringRes int messageRes)
    {
        Context context = resolveContext();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        if(titleRes != 0)
        {
            builder.setTitle(titleRes);
        }
        builder.setMessage(messageRes);
        builder.setPositiveButton(android.R.string.ok, null);

        return show(builder);
    }

    /** 仅提示（无标题） */
    public static AlertDialog alert(@StringRes int messageRes)
    {
        return alert(0, messageRes);
    }

    /** 自定义弹窗 */
    public static AlertDialog custom(@NonNull BuilderConfigurator configurator)
    {
        Context context = resolveContext();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        configurator.configure(builder);
        return show(builder);
    }

    /** 自定义弹窗（可指定点外部是否消失） */
    public static AlertDialog custom(boolean cancelOnTouchOutside, @NonNull BuilderConfigurator configurator)
    {
        Context context = resolveContext();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        configurator.configure(builder);
        return show(builder, cancelOnTouchOutside);
    }

    // ==================== 底层统一 show ====================

    /** 显示弹窗：默认点外部不消失 */
    @NonNull
    private static AlertDialog show(@NonNull AlertDialog.Builder builder)
    {
        return show(builder, false);
    }

    /**
     * 显示弹窗。
     * <p>
     * 【为什么返回可能为 null 却标了 @NonNull？】
     * 绝大多数场景都能拿到 Activity，弹窗正常创建；只有 App 已退到后台、
     * 或调用时正处在 Activity 销毁过程中，才拿不到窗口可依附的 Activity。
     * 这时如果硬 show 会抛 IllegalStateException 直接崩溃 ——
     * 弹一个用户根本看不见的弹窗而崩溃，显然不如静默放弃。
     * 因此这里选择"不弹、返回一个不显示的 dialog 对象"，保证调用方链式调用不 NPE。
     */
    @NonNull
    private static AlertDialog show(@NonNull AlertDialog.Builder builder, boolean cancelOnTouchOutside)
    {
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(cancelOnTouchOutside);

        // 没有活跃 Activity 时不 show：AlertDialog 依附窗口，无 Activity 必然崩溃
        if(resolveActivity() == null)
        {
            Logger.warn("Dialog", "当前没有活跃 Activity，跳过弹窗显示");
            return dialog;
        }

        try
        {
            dialog.show();
        }
        catch(IllegalStateException e)
        {
            // Activity 恰好在此期间被销毁（如弹窗前用户按了返回），同样放弃本次显示
            Logger.warn("Dialog", "弹窗显示失败：" + e.getMessage());
        }

        return dialog;
    }
}
