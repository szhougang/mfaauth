package com.gramess.mfaauth.enums;

/**
 * 【网络类型枚举】—— 当前设备联网所用的传输媒介。
 * <p>
 * 只区分媒介，不细分 2G/3G/4G/5G：
 * 细分需要 TelephonyManager 与 READ_PHONE_STATE 权限，Android 11+ 还进一步受限，
 * 而绝大多数业务场景（"是否该下载大文件""是否提示省流量"）只需知道是 WiFi 还是移动数据。
 * <p>
 * 与 {@code NetworkUtil.getNetworkType()} 配合使用，由 NetworkUtil 负责查询系统能力，
 * 本枚举只负责表达结果。
 */
public enum NetworkType
{
    /** 无网络，或无法判断（Context 未初始化、系统服务异常等） */
    NONE,

    /** WiFi（含 WiFi 热点共享） */
    WIFI,

    /** 移动数据（2G/3G/4G/5G 不区分） */
    MOBILE,

    /** 有线网络（电视、车机、部分平板） */
    ETHERNET,

    /** 其它传输方式：VPN、蓝牙共享、WIFI Aware 等 */
    OTHER
}
