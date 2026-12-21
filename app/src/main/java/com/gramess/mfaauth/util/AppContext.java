package com.gramess.mfaauth.util;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.gramess.mfaauth.R;
import com.gramess.mfaauth.ui.splash.SplashActivity;
import com.gramess.mfaauth.widget.Toast;

import java.io.File;

/**
 * 【全局 Context 工具类】—— 在"没有 Context 的地方"也能拿到 Context。
 * <p>
 * ==================== 一、为什么需要它？ ====================
 * Context 是 Android 里访问"资源 / 系统服务 / 文件目录 / 数据库"的通行证，
 * 一般从三个地方来：
 * Activity / Fragment / View    → 它们本身就是（或能拿到）Context
 * 自定义 View、Adapter          → 通过 getContext() / parent.getContext()
 * 但如果是纯静态工具类、单例、线程、崩溃处理器呢？
 * 这些地方没有 Activity、不参与界面，却可能要用到 Context（比如读文件、取字符串）。
 * 于是就有了这个工具类：App 启动时把 Application 的 Context 存进静态变量，
 * 之后任何地方一句 {@code AppContextProvider.getContext()} 就能拿到。
 * <p>
 * ==================== 二、Application Context 和 Activity Context 的区别 ====================
 * 两种 Context 的"能力"不同：
 * Application Context：生命周期跟随整个 App，永不销毁；但**不能**弹 Dialog、不能启动 Activity
 * （除非加 FLAG_ACTIVITY_NEW_TASK，见下面的 startActivity 说明）
 * Activity Context   ：生命周期跟随页面，能弹 Dialog、能启动 Activity；但页面销毁后它就失效了
 * <p>
 * 工具类里保存的是 **Application Context**，原因：
 * 1. 安全（不会因为页面销毁而失效）
 * 2. 不会内存泄漏（下面第三点）
 * <p>
 * ==================== 三、为什么不会内存泄漏？ ====================
 * 如果把 Activity 存进 static 变量，Activity 就永远无法被回收（static 变量活到进程结束），
 * 整个页面的 View 树都跟着泄漏。而 Application 从 App 启动活到进程结束，
 * 存它等于存了个"本来就永久存在"的对象，所以不存在泄漏问题。
 * 口诀：静态变量里只能放 Application Context，绝不放 Activity Context。
 * <p>
 * ==================== 四、怎么用？ ====================
 * 第 1 步（只需一次）：在 Application.onCreate() 里初始化
 * AppContextProvider.init(this);
 * <p>
 * 第 2 步：任意位置直接调用
 * Context context = AppContextProvider.getContext();          // 拿 Context
 * String name = AppContextProvider.getString(R.string.app_name);  // 取字符串
 * int px = AppContextProvider.dp2px(16);                      // dp 转 px
 */
public final class AppContext
{
    /**
     * 绑定到主线程 Looper 的静态 Handler。
     * <p>
     * 【为什么是 final static？】
     *   · static：与 AppContext 同生命周期，进程级单例，避免每次都 new Handler 重建 MessageQueue 关联。
     *   · final：初始化一次就不再换 Handler（换 Looper 是反模式）。
     *   · 主线程 Looper 是系统在进程启动时就创建好的，直接 new Handler(Looper.getMainLooper()) 即可，
     *     无需任何额外初始化。
     */
    private final static Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * 全局唯一的 Application Context。
     * volatile 关键字：保证多线程环境下，一个线程写入后其他线程能立刻看到最新值
     * （否则可能出现某个线程读到 null 的情况）。
     */
    private static volatile Context appContext;

    private AppContext()
    {
        // 工具类，禁止实例化
    }

    // ==================== 初始化 ====================

    /**
     * 初始化 —— 必须在 Application.onCreate() 里调用，且只调用一次。
     *
     * @param application App 的 Application 对象（直接传 this）
     */
    public static void init(@NonNull Application application)
    {
        // getApplicationContext() 返回的一定是 Application 级 Context（哪怕传进来的是 Activity）
        appContext = application.getApplicationContext();
    }

    /**
     * 是否已初始化。极少数情况下（如在其它进程/工具类里）可以用来先判断再取。
     */
    public static boolean isInitialized()
    {
        return appContext != null;
    }

    // ==================== 取 Context ====================

    /**
     * 获取全局 Context（最常用的方法）。
     * <p>
     * 注意：返回的是 Application Context，
     * 所以**不要**用它弹 Dialog（会崩溃），弹窗请传 Activity。
     *
     * @throws IllegalStateException 忘记在 Application 里 init() 时抛出，
     *                               让问题立刻暴露，而不是等到后面莫名其妙地空指针
     */
    @NonNull
    public static Context getContext()
    {
        Context context = appContext;
        if(context == null)
        {
            throw new IllegalStateException("AppContextProvider 尚未初始化，请在 QrScannerApp.onCreate() 中调用 AppContextProvider.init(this)");
        }
        return context;
    }

    /**
     * 获取全局 Context，未初始化时返回 null（不抛异常）。
     * 适合用在"崩溃处理"这类不能抛异常的流程里。
     */
    @Nullable
    public static Context getContextOrNull()
    {
        return appContext;
    }

    /**
     * 获取 Application 对象。
     * Application 常用于：注册生命周期回调、判断 App 是否在前台等。
     */
    @NonNull
    public static Application getApplication()
    {
        Context context = getContext();
        if(context instanceof Application)
        {
            return (Application) context;
        }
        // 兜底：理论上 init() 传的一定是 Application，这里只是防御式写法
        throw new IllegalStateException("AppContextProvider 持有的不是 Application");
    }

    // ==================== 常用便捷方法 ====================
    // 下面这些只是"少写一个 getContext()."的糖，按需使用

    /**
     * 获取路径
     */
    public static File getFilesDir(String path)
    {
        return getContext().getExternalFilesDir(path);
    }

    /**
     * 获取资源对象（字符串、颜色、尺寸等资源都从这里取）
     */
    @NonNull
    public static Resources getResources()
    {
        return getContext().getResources();
    }

    /**
     * 取 strings.xml 里的字符串
     */
    @NonNull
    public static String getString(@StringRes int resId)
    {
        return getContext().getString(resId);
    }

    /**
     * 取带占位符的字符串，如 strings.xml 里的：
     * <string name="label_format">类型：%1$s</string>
     * 调用：AppContextProvider.getString(R.string.label_format, "QR_CODE") → "类型：QR_CODE"
     */
    @NonNull
    public static String getString(@StringRes int resId, Object... formatArgs)
    {
        return getContext().getString(resId, formatArgs);
    }

    /**
     * 取 colors.xml 里的颜色值（返回 ARGB int，如 0xFF1565C0）
     */
    public static int getColor(@ColorRes int resId)
    {
        // Context.getColor 需要 API 23+，本项目 minSdk 36，可以直接用
        return getContext().getColor(resId);
    }

    /**
     * 取 drawable 资源
     */
    @NonNull
    public static Drawable getDrawable(@DrawableRes int resId)
    {
        return getContext().getDrawable(resId);
    }

    /**
     * 通过系统服务名获取系统服务，如：
     * AppContextProvider.getSystemService(Context.CONNECTIVITY_SERVICE)   // 网络
     * AppContextProvider.getSystemService(Context.LOCATION_SERVICE)       // 定位
     */
    @Nullable
    public static Object getSystemService(@NonNull String name)
    {
        return getContext().getSystemService(name);
    }

    /**
     * 获取布局填充器（非界面类里想 inflate 布局时用）
     */
    @NonNull
    public static LayoutInflater getLayoutInflater()
    {
        return LayoutInflater.from(getContext());
    }

    /**
     * dp → px。
     * 布局里写的 16dp 是"设备无关像素"，代码里设置尺寸要用 px，
     * 所以需要按屏幕密度换算：px = dp × density。
     */
    public static int dp2px(float dp)
    {
        // density 是设备密度倍率：1dp = density 个物理像素
        // +0.5f 是四舍五入的技巧（(int) 是截断取整，会丢掉小数）
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    /**
     * px → dp（dp2px 的逆运算）
     */
    public static float px2dp(float px)
    {
        return px / getResources().getDisplayMetrics().density;
    }

    /**
     * 复制文本到系统剪贴板
     * @param text
     */
    public static void copyToClipboard(String label, String text)
    {
        // 通过系统服务拿剪贴板管理器
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if(cm != null)
        {                              // 拿到了
            cm.setPrimaryClip(ClipData.newPlainText(label, text));  // 写入剪贴板
            Toast.show(R.string.msg_copied);  // 提示已复制
        }
        else
        {                                       // 拿不到
            Toast.show(R.string.msg_copy_failed);  // 提示失败
        }
    }

    /**
     * 用 Application Context 启动一个 Activity。
     * <p>
     * 【为什么必须加 FLAG_ACTIVITY_NEW_TASK？】
     * 系统要求"从 Activity 以外的 Context 启动新页面"时，必须新建一个任务栈，
     * 否则会抛 AndroidRuntimeException: Calling startActivity() from outside of an Activity context
     * requires the FLAG_ACTIVITY_NEW_TASK flag.
     */
    public static void startActivity(@NonNull Intent intent)
    {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        getContext().startActivity(intent);
    }

    // ==================== 主线程投递 ====================

    /**
     * 当前代码是否运行在主线程上。
     * <p>
     * 典型用途：在 callback 里拿到结果时，先判一下是否主线程，是就直接 update UI，
     * 不是就 post 回主线程：
     * <pre>{@code
     * if(AppContext.isMainThread()) { updateUi(); }
     * else                         { AppContext.post(this::updateUi); }
     * }</pre>
     */
    public static boolean isMainThread()
    {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    /**
     * 把一个 Runnable 投递到主线程执行。
     * <p>
     * 【已经在主线程会怎样？】
     *   post 仍然会把任务塞到 MessageQueue 队尾，等到当前消息消费完才执行——会有几百微秒延迟。
     *   大多数场景"晚一帧"无所谓；如果确实要紧，可以用 {@link #runOnUiThread} 同步执行。
     *
     * @param runnable 要在主线程执行的代码块
     */
    public static void post(@NonNull Runnable runnable)
    {
        mainHandler.post(runnable);
    }

    /**
     * 延迟 N 毫秒投递到主线程（定时器/防抖场景常用）。
     *
     * @param runnable   要在主线程执行的代码块
     * @param delayMillis 延迟时长，单位毫秒
     */
    public static void postDelayed(@NonNull Runnable runnable, long delayMillis)
    {
        mainHandler.postDelayed(runnable, delayMillis);
    }

    /**
     * 取消已投递的 Runnable（配合 post/postDelayed 使用，cancel 必须传同一个 Runnable 引用）。
     * <p>
     * 因为 Handler 用引用比较，所以必须保留原 Runnable 引用，否则 removeCallbacks 失效。
     *
     * @param runnable 已通过 post/postDelayed 投递、想取消的 Runnable
     */
    public static void cancel(@NonNull Runnable runnable)
    {
        mainHandler.removeCallbacks(runnable);
    }

    /**
     * 取消所有通过本类 post / postDelayed 投递的任务。
     * <p>
     * 注意：会取消所有 Runnable，包括其他模块投递的，慎用。
     * 一般用于页面销毁时清理。
     */
    public static void cancelAll()
    {
        mainHandler.removeCallbacksAndMessages(null);
    }

    /**
     * 智能版：在主线程上"立即"执行；不在则"投递"过去。
     * <p>
     * 和 {@link #post} 的区别：
     *   · post 永远走 MessageQueue 队尾（不在主线程时也得等调度）
     *   · runOnUiThread 在主线程时直接 run()，少一层排队
     * <p>
     * 语义与 Activity.runOnUiThread 一致——名字也一致。
     */
    public static void runOnUiThread(@NonNull Runnable runnable)
    {
        if(isMainThread())
        {
            runnable.run();
        }
        else
        {
            mainHandler.post(runnable);
        }
    }

    /**
     * 重启APP
     */
    public static void restart()
    {
        // 用 Application Context，避免任务执行时 LoginActivity 已被销毁
        Context appContext = getApplication().getApplicationContext();

        // 1. 清掉旧任务栈，从启动页冷启动；PendingIntent 由系统在进程外发起，必须带 NEW_TASK
        Intent intent = new Intent(appContext, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // 2. 交给系统服务持有 PendingIntent，100ms 后由系统拉起新进程
        PendingIntent pendingIntent = PendingIntent.getActivity(appContext, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) appContext.getSystemService(Context.ALARM_SERVICE);
        if(am == null)
        {
            // 拿不到系统服务时绝不能杀进程，否则只退出不重启；降级为直接重启任务栈
            appContext.startActivity(intent);
            return;
        }

        am.set(AlarmManager.RTC, System.currentTimeMillis() + 100, pendingIntent);

        // 3. 结束当前进程，让所有单例与 SDK 按新环境重新初始化
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

    /**
     * 退出 App：结束当前任务栈并移出「最近任务」列表。
     * 不主动杀进程，交给系统回收，让各页面 onDestroy 正常执行。
     */
    public static void exit()
    {
        Activity activity = AppActivity.getCurrentActivity();
        if(activity == null)
        {
            return;
        }

        activity.finishAndRemoveTask();   // API 21+（minSdk 36 可用）；想保留最近任务记录就改成 finishAffinity()

        // 仅当需要立刻清空内存状态时才放开下面两行：
        // 会跳过 onDestroy，统计/推送 SDK 可能来不及收尾，也可能把进程重新拉起。
        // android.os.Process.killProcess(android.os.Process.myPid());
        // System.exit(0);
    }
}
