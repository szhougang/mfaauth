package com.gramess.mfaauth.widget;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.listener.ClickListener;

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


    /** 确认弹窗（无标题） */
    public static AlertDialog confirm(@NonNull Context context, String messageRes, @NonNull ClickListener listener)
    {
        return confirm(context, messageRes, null, listener);
    }

    /**
     * 确认弹窗（无标题 + 自定义确认按钮文字）
     *
     * @param context     上下文
     * @param messageRes  正文
     * @param confirmText 确认按钮文字（0 表示用默认"确定"）
     * @param listener    点确认后的回调
     */
    public static AlertDialog confirm(@NonNull Context context, String messageRes, String confirmText, @NonNull ClickListener listener)
    {
        return confirm(context, messageRes, confirmText, null, listener);
    }

    /**
     * 确认弹窗（无标题 + 自定义确认按钮文字）
     *
     * @param context     上下文
     * @param messageRes  正文
     * @param confirmText 确认按钮文字（null 表示用默认"确定"）
     * @param cancelText  取消按钮文字（null 表示用默认"取消"）
     * @param listener    点确认后的回调
     */
    public static AlertDialog confirm(@NonNull Context context, String messageRes, String confirmText, String cancelText, @NonNull ClickListener listener)
    {
        return confirm(context, null, messageRes, confirmText, cancelText, listener);
    }

    /**
     * 确认弹窗：有"取消"和"确认"两个按钮。
     * 默认点外部不消失。
     */
    public static AlertDialog confirm(@NonNull Context context, String titleRes, String messageRes, String confirmText, String cancelText, @NonNull ClickListener listener)
    {
        return confirm(context, titleRes, messageRes, confirmText, cancelText, listener, null);
    }

    /**
     * 确认弹窗：有"取消"和"确认"两个按钮。
     * 默认点外部不消失。
     */
    public static AlertDialog confirm(@NonNull Context context, String titleRes, String messageRes, String confirmText, String cancelText, @NonNull ClickListener confirmListener, ClickListener cancelListener)
    {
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
    public static AlertDialog alert(@NonNull Context context, @StringRes int titleRes, @StringRes int messageRes)
    {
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
    public static AlertDialog alert(@NonNull Context context, @StringRes int messageRes)
    {
        return alert(context, 0, messageRes);
    }

    /** 自定义弹窗 */
    public static AlertDialog custom(@NonNull Context context, @NonNull BuilderConfigurator configurator)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        configurator.configure(builder);
        return show(builder);
    }

    /** 自定义弹窗（可指定点外部是否消失） */
    public static AlertDialog custom(@NonNull Context context, boolean cancelOnTouchOutside, @NonNull BuilderConfigurator configurator)
    {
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

    /** 显示弹窗 */
    @NonNull
    private static AlertDialog show(@NonNull AlertDialog.Builder builder, boolean cancelOnTouchOutside)
    {
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(cancelOnTouchOutside);
        dialog.show();
        return dialog;
    }
}
