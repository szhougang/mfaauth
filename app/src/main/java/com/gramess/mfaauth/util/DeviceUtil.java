package com.gramess.mfaauth.util;

import android.annotation.SuppressLint;
import android.media.MediaDrm;
import android.os.Build;
import android.provider.Settings;

import androidx.annotation.NonNull;

import java.util.UUID;

public final class DeviceUtil
{
    private final static String TAG = "DeviceId";

    private static String sAndroidId;

    private DeviceUtil()
    {
        // 工具类，禁止实例化
    }

    /**
     * 取 ANDROID_ID（设备唯一标识，卸载重装可能变化）
     */
    @NonNull
    public static String getDeviceId()
    {
        if(sAndroidId != null)
        {
            Logger.info(TAG, "DeviceId已存在");
            return sAndroidId;
        }

        sAndroidId = getMediaDrmId();
        if(sAndroidId != null)
        {
            Logger.info(TAG, "通过MediaDrm获取DeviceId");
            return sAndroidId;
        }

        @SuppressLint("HardwareIds")
        String id = Settings.Secure.getString(AppContext.getContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        if("9774d56d682e549c".equals(id))
        {
            id = "-";
        }

        Logger.info(TAG, "通过Settings.Secure.ANDROID_ID获取DeviceId");

        sAndroidId = id;
        return id;
    }

    /**
     * 设备制造商，如 Xiaomi、HUAWEI、samsung
     */
    @NonNull
    public static String getManufacturer()
    {
        String value = Build.MANUFACTURER;
        return (value == null || value.isEmpty()) ? "—" : value;
    }

    /**
     * 设备品牌，如 Xiaomi、HUAWEI
     */
    @NonNull
    public static String getBrand()
    {
        String value = Build.BRAND;
        return (value == null || value.isEmpty()) ? "—" : value;
    }

    /**
     * 设备型号，如 M2102J2SC、P40
     */
    @NonNull
    public static String getModel()
    {
        String value = Build.MODEL;
        return (value == null || value.isEmpty()) ? "—" : value;
    }

    /**
     * 设备名（用户可见，如"张三的手机"）
     */
    @NonNull
    public static String getDeviceName()
    {
        String value = Build.DEVICE;
        return (value == null || value.isEmpty()) ? "—" : value;
    }

    /**
     * 系统 API 等级，如 34
     */
    public static int getSdkInt()
    {
        return Build.VERSION.SDK_INT;
    }

    /**
     * 系统版本信息，如 Android 14 (API 34)
     */
    @NonNull
    public static String getSystemVersion()
    {
        int sdk = getSdkInt();
        return getVersionName(sdk);
    }

    /**
     * 获取SDK版本名称
     */
    public static String getVersionName(int sdk)
    {
        return "Android " + sdkToVersion(sdk) + " (API " + sdk + ")";
    }

    /**
     * CPU 架构，如 arm64-v8a
     */
    @NonNull
    public static String getCpuAbi()
    {
        // minSdk 31：Build.CPU_ABI（API 21 起废弃）不再使用
        String[] abis = Build.SUPPORTED_ABIS;
        return (abis != null && abis.length > 0) ? abis[0] : "—";
    }

    /**
     * 获取设备ID
     */
    private static String getMediaDrmId()
    {
        MediaDrm drm = null;
        try
        {
            // Widevine 是几乎全 Android 设备都内置的 DRM 系统的固定 UUID。
            // Java 的 long 字面量后缀只有一个 L（写成 LL 是 C# 语法，会编译报错）：
            //   高 64 位 0xEDEF8BA679D64ACEL ← edef8ba6-79d6-4ace
            //   低 64 位 0xA3C827DCD51A21FL  ← a3c8-27dcd51a21f
            UUID widevineUuid = new UUID(0xEDEF8BA679D64ACEL, 0xA3C827DCD51A21FL);
            drm = new MediaDrm(widevineUuid);
            byte[] idBytes = drm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID);
            if(idBytes == null || idBytes.length == 0)
            {
                // 个别设备/模拟器取不到 → 返回 null 走兜底
                Logger.warn(TAG, "个别设备/模拟器取不到");
                return null;
            }

            // 转成十六进制字符串（和 ANDROID_ID 展示风格一致）
            StringBuilder sb = new StringBuilder();
            for(byte b : idBytes)
            {
                sb.append(String.format("%02x", b));
            }
            String id = sb.toString();
            return id.isEmpty() ? null : id;
        }
        catch(Exception e)
        {
            // 未见 Widevine 模块或运行异常（少数国行设备/模拟器）→ 返回 null 走兜底
            Logger.warn(TAG, "未见 Widevine 模块或运行异常（少数国行设备/模拟器）");
            return null;
        }
        finally
        {
            if(drm != null)
            {
                drm.close();                          // 用完释放底层资源，防止泄漏
            }
        }
    }

    /**
     * API 数字 → Android 版本名（34→"14"）
     */
    private static String sdkToVersion(int sdk)
    {
        return switch(sdk)
        {                                 // 挨个匹配
            case 21 -> "5.0";                     // API 21 = Android 5.0
            case 22 -> "5.1";
            case 23 -> "6.0";
            case 24 -> "7.0";                     // API 24 = Android 7.0
            case 25 -> "7.1";                     // …依此类推
            case 26 -> "8.0";
            case 27 -> "8.1";
            case 28 -> "9.0";
            case 29 -> "10";
            case 30 -> "11";
            case 31 -> "12";
            case 32 -> "12L";
            case 33 -> "13";
            case 34 -> "14";
            case 35 -> "15";
            case 36 -> "16";
            case 37 -> "17";
            default -> "API " + sdk;              // 没匹配上就显示原始数字
        };
    }
}
