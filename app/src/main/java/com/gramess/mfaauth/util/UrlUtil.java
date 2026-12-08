package com.gramess.mfaauth.util;

import android.os.Build;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.StringJoiner;

public final class UrlUtil
{
    private UrlUtil()
    {
        // 工具类，禁止实例化
    }

    /**
     * URL编码
     *
     * @param url
     * @return
     */
    public static String encode(String url)
    {
        try
        {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? URLEncoder.encode(url, StandardCharsets.UTF_8) : URLEncoder.encode(url, "utf-8");
        }
        catch(Exception ignored)
        {
        }
        return url;
    }

    /**
     * URL解码
     *
     * @param url
     * @return
     */
    public static String decode(String url)
    {
        try
        {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? URLDecoder.decode(url, StandardCharsets.UTF_8) : URLDecoder.decode(url, "utf-8");
        }
        catch(Exception ignored)
        {
        }
        return url;
    }

    /**
     * 组织HTTP查询字符串
     *
     * @param params
     * @return
     */
    public static <T> String buildQueryString(Map<String, T> params)
    {
        return buildQueryString(params, true);
    }

    /**
     * 组织HTTP查询字符串
     *
     * @param params
     * @param encode
     * @return
     * @param <T>
     */
    public static <T> String buildQueryString(Map<String, T> params, boolean encode)
    {
        if(params == null)
        {
            return "";
        }

        StringJoiner joiner = new StringJoiner("&");
        for(Map.Entry<String, T> entry : params.entrySet())
        {
            String key = entry.getKey();
            T val = entry.getValue();
            if(val == null)
            {
                continue;
            }

            // 设置GET信息
            joiner.add(key + "=" + (encode ? encode(val.toString()) : val.toString()));
        }

        return joiner.toString();
    }
}
