package com.gramess.mfaauth.util;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 日志工具类。
 * <p>
 * 特性：
 * 1. 级别控制：VERBOSE / DEBUG / INFO / WARN / ERROR / NONE；
 * 2. 占位符 "{}" 拼接：d("TAG", "name={}, age={}", name, age)；
 * 3. 不传 TAG 时自动使用调用类名；
 * 4. 全局开关 setDebug(false) 可一键关闭；
 * 5. 可选输出线程、方法、行号。
 * <p>
 * 用法：
 * <pre>
 * Logger.setLevel(KLogUtil.Level.DEBUG);
 * Logger.debug("TAG", "value={}", value);
 * Logger.error("TAG", "error: {}", msg, throwable);
 * </pre>
 */
public final class Logger
{
    /** 日志级别，数值越小越详细 */
    public enum Level
    {
        VERBOSE(Log.VERBOSE),
        DEBUG(Log.DEBUG),
        INFO(Log.INFO),
        WARN(Log.WARN),
        ERROR(Log.ERROR),
        NONE(Log.ASSERT + 1);   // 关闭所有日志

        final int value;

        Level(int value)
        {
            this.value = value;
        }
    }

    private static Level sLevel = Level.DEBUG;      // 默认 DEBUG
    private static boolean sDebug = true;           // 全局开关
    private static boolean sShowThread = true;     // 是否显示线程/方法/行号
    private static String sGlobalTag = "KLog";      // 默认 TAG

    private final static String PLACEHOLDER = "{}";

    private Logger()
    {
        throw new UnsupportedOperationException("no instance");
    }

    // ---------------- 配置 ----------------

    /** 设置日志级别 */
    public static void setLevel(@NonNull Level level)
    {
        sLevel = level;
    }

    /** 全局开关：false 时所有日志都不打印（优先级高于 level） */
    public static void setDebug(boolean debug)
    {
        sDebug = debug;
    }

    /** 是否显示线程、方法名、行号 */
    public static void setShowThread(boolean show)
    {
        sShowThread = show;
    }

    /** 设置默认 TAG（不传 TAG 时使用） */
    public static void setGlobalTag(@NonNull String tag)
    {
        sGlobalTag = tag;
    }

    // ---------------- 便捷方法（自动 TAG） ----------------
    public static void verbose(String msg, Object... args)
    {
        log(Level.VERBOSE, null, msg, null, args);
    }
    public static void debug(String msg, Object... args)
    {
        log(Level.DEBUG, null, msg, null, args);
    }
    public static void info(String msg, Object... args)
    {
        log(Level.INFO, null, msg, null, args);
    }
    public static void warn(String msg, Object... args)
    {
        log(Level.WARN, null, msg, null, args);
    }
    public static void error(String msg, Object... args)
    {
        log(Level.ERROR, null, msg, null, args);
    }
    public static void error(String msg, Throwable tr, Object... args)
    {
        log(Level.ERROR, null, msg, tr, args);
    }

    // ---------------- 指定 TAG ----------------
    public static void verbose(@Nullable String tag, String msg, Object... args)
    {
        log(Level.VERBOSE, tag, msg, null, args);
    }
    public static void debug(@Nullable String tag, String msg, Object... args)
    {
        log(Level.DEBUG, tag, msg, null, args);
    }
    public static void info(@Nullable String tag, String msg, Object... args)
    {
        log(Level.INFO, tag, msg, null, args);
    }
    public static void warn(@Nullable String tag, String msg, Object... args)
    {
        log(Level.WARN, tag, msg, null, args);
    }
    public static void error(@Nullable String tag, String msg, Object... args)
    {
        log(Level.ERROR, tag, msg, null, args);
    }
    public static void error(@Nullable String tag, String msg, Throwable tr, Object... args)
    {
        log(Level.ERROR, tag, msg, tr, args);
    }

    // ---------------- 核心 ----------------
    private static void log(Level level, @Nullable String tag, String msg, @Nullable Throwable tr, Object... args)
    {
        if(!sDebug)
        {
            return;
        }
        if(level.value < sLevel.value)
        {
            return;
        }
        if(level == Level.NONE)
        {
            return;
        }

        String finalTag = tag;
        if(finalTag == null || finalTag.isEmpty())
        {
            finalTag = autoTag();
        }

        String finalMsg = format(msg, args);
        if(sShowThread)
        {
            finalMsg = buildPrefix() + finalMsg;
        }

        switch(level)
        {
            case VERBOSE:
                if(tr != null)
                {
                    Log.v(finalTag, finalMsg, tr);
                }
                else
                {
                    Log.v(finalTag, finalMsg);
                }
                break;
            case DEBUG:
                if(tr != null)
                {
                    Log.d(finalTag, finalMsg, tr);
                }
                else
                {
                    Log.d(finalTag, finalMsg);
                }
                break;
            case INFO:
                if(tr != null)
                {
                    Log.i(finalTag, finalMsg, tr);
                }
                else
                {
                    Log.i(finalTag, finalMsg);
                }
                break;
            case WARN:
                if(tr != null)
                {
                    Log.w(finalTag, finalMsg, tr);
                }
                else
                {
                    Log.w(finalTag, finalMsg);
                }
                break;
            case ERROR:
                if(tr != null)
                {
                    Log.e(finalTag, finalMsg, tr);
                }
                else
                {
                    Log.e(finalTag, finalMsg);
                }
                break;
        }
    }

    /** 占位符替换：{} 依次替换为 args；多余的 {} 保持原样；args 多余忽略 */
    @NonNull
    private static String format(@Nullable String msg, @Nullable Object... args)
    {
        if(msg == null)
        {
            return "null";
        }
        if(args == null || args.length == 0)
        {
            return msg;
        }

        StringBuilder sb = new StringBuilder(msg.length() + 16);
        int argIndex = 0;
        int start = 0;
        while(true)
        {
            int idx = msg.indexOf(PLACEHOLDER, start);
            if(idx < 0)
            {
                sb.append(msg, start, msg.length());
                break;
            }
            sb.append(msg, start, idx);
            if(argIndex < args.length)
            {
                sb.append(safeString(args[argIndex]));
                argIndex++;
            }
            else
            {
                sb.append(PLACEHOLDER);   // 参数不够，保留 {}
            }
            start = idx + PLACEHOLDER.length();
        }
        return sb.toString();
    }

    @NonNull
    private static String safeString(@Nullable Object obj)
    {
        if(obj == null)
        {
            return "null";
        }
        try
        {
            return String.valueOf(obj);
        }
        catch(Exception e)
        {
            return "<toString error: " + e.getMessage() + ">";
        }
    }

    /** 自动 TAG：调用栈里第一个非 KLogUtil 的类简单名 */
    @NonNull
    private static String autoTag()
    {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for(StackTraceElement e : stack)
        {
            String cls = e.getClassName();
            if(!isSystemClass(cls))
            {
                int dot = cls.lastIndexOf('.');
                String simple = dot >= 0 ? cls.substring(dot + 1) : cls;
                int dollar = simple.indexOf('$');
                if(dollar > 0)
                {
                    simple = simple.substring(0, dollar);
                }
                return simple;
            }
        }
        return sGlobalTag;
    }

    /** 线程/方法/行号前缀 */
    @NonNull
    private static String buildPrefix()
    {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for(StackTraceElement e : stack)
        {
            String cls = e.getClassName();
            if(!isSystemClass(cls))
            {
                int dot = cls.lastIndexOf('.');
                String simple = dot >= 0 ? cls.substring(dot + 1) : cls;
                return "[" + Thread.currentThread().getName() + "][" + simple + "." + e.getMethodName() + ":" + e.getLineNumber() + "] ";
            }
        }
        return "";
    }

    /** 判断是否为系统类 */
    private static boolean isSystemClass(String cls)
    {
        return cls.startsWith("java.")
                || cls.startsWith("android.")
                || cls.startsWith("dalvik.")
                || cls.startsWith("com.android.")
                || cls.equals(Logger.class.getName())
                || cls.equals(Thread.class.getName());
    }
}
