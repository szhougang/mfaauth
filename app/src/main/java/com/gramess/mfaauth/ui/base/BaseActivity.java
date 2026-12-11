package com.gramess.mfaauth.ui.base;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.gramess.mfaauth.util.AppContext;
import com.gramess.mfaauth.util.Logger;

public abstract class BaseActivity extends AppCompatActivity
{
    private final static String TAG = "Base";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
    }

    /**
     * 状态栏=primary色 的标准接法：
     * - AppBarLayout 背景顶到状态栏后（透明状态栏透出 primary）
     * - 只把 Toolbar 内容下移，不推根布局（否则透出浅色背景变白条）
     */
    protected void applyPrimaryStatusBar(@NonNull View appBar, @NonNull View toolbar)
    {
        // 1) AppBarLayout 高度 = wrap_content + 顶部 inset（背景铺到状态栏后）
        ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets c = insets.getInsets(WindowInsetsCompat.Type.displayCutout());
            int top = Math.max(b.top, c.top);

            Logger.info(TAG, "appBar b.top:{} c.top:{} top:{}", b.top, c.top, top);

            // 用 paddingTop 让背景延伸，内容不被压（AppBarLayout 背景会填满 padding 区）
            v.setPadding(0, top - AppContext.dp2px(6), 0, 0);
            return insets; // 继续传给 Toolbar
        });

        // 2) Toolbar 左右避让挖孔（横屏），不碰 top（已由 AppBarLayout 处理）
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets c = insets.getInsets(WindowInsetsCompat.Type.displayCutout());
            int start = Math.max(b.left, c.left);
            int end = Math.max(b.right, c.right);

            Logger.info(TAG, "toolbar b.left:{}, c.left:{} b.right:{}, c.right:{} start:{} end:{}", b.left, c.left, b.right, c.right, start, end);

            v.setPadding(start, 0, end, 0);
            return WindowInsetsCompat.CONSUMED;
        });

        // 3) 底部视图避开导航栏/手势条
        /* if(bottomView != null)
        {
            ViewCompat.setOnApplyWindowInsetsListener(bottomView, (v, insets) -> {
                int nav = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
                lp.bottomMargin = lp.bottomMargin + nav;
                v.setLayoutParams(lp);
                return insets;
            });
        } */

        // 4) primary 是深色 → 状态栏图标白色
        WindowInsetsControllerCompat ctrl = ViewCompat.getWindowInsetsController(getWindow().getDecorView());
        if(ctrl != null)
        {
            ctrl.setAppearanceLightStatusBars(false);
        }
    }
}
