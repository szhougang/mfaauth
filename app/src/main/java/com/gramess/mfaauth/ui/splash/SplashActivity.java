package com.gramess.mfaauth.ui.splash;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.gramess.mfaauth.BuildConfig;
import com.gramess.mfaauth.R;
import com.gramess.mfaauth.databinding.ActivitySplashBinding;
import com.gramess.mfaauth.ui.main.MainActivity;
import com.gramess.mfaauth.util.AppContext;

/**
 * 【启动页】App 冷启动后第一个画面，展示图标 + 应用名，
 * 停留 {@link #SPLASH_DURATION} 毫秒后跳转主界面。
 * <p>
 * 1. 零闪烁：主题（Theme.MFAAuth.Splash）把 windowBackground 设成纯白，
 * 系统渲染"第一帧"时显示的就是白底，和本页布局背景一致。
 * 2. 定时跳转：Handler.postDelayed 延迟 1.2 秒。
 * 3. 不留在返回栈：跳转后 finish()，用户在主界面按返回键直接退出 App。
 */
public class SplashActivity extends AppCompatActivity
{
    /** 停留时长 */
    private final static long SPLASH_DURATION = 1200;

    /** 视图绑定 */
    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.tvVersion.setText(getString(R.string.version_format, BuildConfig.VERSION_NAME));

        AppContext.postDelayed(this::goMain, SPLASH_DURATION);
    }

    /**
     * 跳转主界面并关掉自己
     */
    private void goMain()
    {
        // 页面已在关闭流程中，不再重复启动
        if(isFinishing() || isDestroyed())
        {
            return;
        }

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    /**
     * 防重复跳转：用户在启动页停留期间按返回键离开 → 取消定时任务
     */
    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        AppContext.cancelAll();
        binding = null;
    }
}
