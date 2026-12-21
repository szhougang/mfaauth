package com.gramess.mfaauth.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gramess.mfaauth.enums.NetworkType;

public final class NetworkUtil
{
    private NetworkUtil()
    {
        // 工具类，禁止实例化
    }

    /**
     * 是否有可用网络（能上网）
     */
    public static boolean isAvailable()
    {
        Context context = AppContext.getContextOrNull();
        if(context == null)
        {
            return false;
        }

        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm == null)
        {
            return false;
        }

        Network network = cm.getActiveNetwork();
        if(network == null)
        {
            return false;
        }

        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    /**
     * 获取当前网络类型（WiFi / 移动数据 / 有线 / 其它 / 无网络）。
     *
     * @return 当前网络类型，永远不为 null
     */
    @NonNull
    public static NetworkType getNetworkType()
    {
        NetworkCapabilities caps = getCapabilities();
        if(caps == null)
        {
            return NetworkType.NONE;
        }

        if(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))
        {
            return NetworkType.WIFI;
        }

        if(caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
        {
            return NetworkType.MOBILE;
        }

        if(caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
        {
            return NetworkType.ETHERNET;
        }

        // VPN、蓝牙共享、WIFI Aware 等
        return NetworkType.OTHER;
    }

    /**
     * 当前是否在 WiFi 下。
     * <p>
     * 与 {@code getNetworkType() == WIFI} 的区别：本方法会透过 VPN 判断底层传输，
     * 挂 VPN 但实际走 WiFi 时，这里返回 true，而 getNetworkType() 返回 OTHER。
     * 下载大文件、提示"当前为 WiFi"这类场景用它更准。
     */
    public static boolean isWifi()
    {
        NetworkCapabilities caps = getCapabilities();
        return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    }

    /**
     * 当前是否在使用移动数据。
     *
     * @see #isWifi()
     */
    public static boolean isMobile()
    {
        NetworkCapabilities caps = getCapabilities();
        return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
    }

    /**
     * 取当前活跃网络的 Capabilities，拿不到返回 null。
     * <p>
     * 抽出来避免 getNetworkType/isWifi/isMobile 三处重复同样的判空链路。
     */
    @Nullable
    private static NetworkCapabilities getCapabilities()
    {
        Context context = AppContext.getContextOrNull();
        if(context == null)
        {
            return null;
        }

        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if(cm == null)
        {
            return null;
        }

        Network network = cm.getActiveNetwork();
        if(network == null)
        {
            return null;
        }

        return cm.getNetworkCapabilities(network);
    }
}
