package com.gramess.mfaauth.util;

import android.app.Activity;
import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gramess.mfaauth.lifecycle.ActivityLifecycleCallback;

import java.lang.ref.WeakReference;

/**
 * 【全局 Activity 管理工具】—— 追踪前台 Activity。
 * <p>
 * 解决什么问题：
 *   · 工具类（如 Notifications、Loading、ProgressDialog）没有 Activity 载体，
 *     但某些场景（申请运行时权限、弹 Dialog）必须有 Activity。
 * <p>
 * 用法：
 *   1. 在 Application.onCreate() 里调 {@link #init(Application)}（在 AppContext.init() 之后）；
 *   2. 任意位置 {@code Activity activity = AppActivity.getCurrentActivity();}
 * <p>
 * 注意：
 *   · {@link #getCurrentActivity()} 可能为 null（App 在后台、或还没 Activity），用前必须判空。
 *   · 返回的 Activity 内部已判 isFinishing()/isDestroyed()，拿到的都是活跃的。
 *   · 不要长期持有返回的 Activity，用完即弃，防止内存泄漏。
 */
public final class AppActivity
{
    private final static String TAG = "AppActivity";

    private AppActivity()
    {
        // 工具类，禁止实例化
    }

    /** 当前前台 Activity（弱引用，防泄漏） */
    private static WeakReference<Activity> currentActivity = new WeakReference<>(null);


    // ==================== 初始化 ====================

    /**
     * 注册 Activity 生命周期监听。
     * 必须在 Application.onCreate() 里调用一次（AppContext.init() 之后）。
     *
     * @param application App 的 Application 对象
     */
    public static void init(@NonNull Application application)
    {
        application.registerActivityLifecycleCallbacks(new ActivityLifecycleCallback() {
            @Override
            public void onActivityResumed(@NonNull Activity activity)
            {
                // 页面来到前台 → 记下它
                currentActivity = new WeakReference<>(activity);
                Logger.info(TAG, "页面来到前台: {}", activity.getClass().getName());
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity)
            {
                // 页面销毁 → 如果记的就是它，清掉引用防泄漏
                if(currentActivity.get() == activity)
                {
                    currentActivity = new WeakReference<>(null);
                }

                Logger.info(TAG, "页面销毁: {}", activity.getClass().getName());
            }
        });
    }

    // ==================== 取前台 Activity ====================

    /**
     * 获取当前前台 Activity。
     * <p>
     * 返回 null 的情况：
     *   · App 在后台（没有 Activity 在前台）
     *   · 还没有 Activity 创建
     *   · 当前 Activity 正在 finishing / destroyed
     *
     * @return 活跃的前台 Activity，或 null
     */
    @Nullable
    public static Activity getCurrentActivity()
    {
        Activity activity = currentActivity.get();
        if(activity == null || activity.isFinishing() || activity.isDestroyed())
        {
            return null;
        }
        return activity;
    }

    /**
     * 是否有活跃的前台 Activity。
     */
    public static boolean hasActivity()
    {
        return getCurrentActivity() != null;
    }
}
