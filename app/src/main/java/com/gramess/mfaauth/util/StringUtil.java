package com.gramess.mfaauth.util;

import java.util.Locale;

public final class StringUtil
{
    private StringUtil()
    {
        // 工具类，禁止实例化
    }

    /**
     * 字节数转可读大小
     */
    public static String formatSize(long bytes)
    {
        String sizeName = "unknown";
        if(bytes != -1)
        {
            String unit = "B";
            double mod = 1;
            if(bytes >= 1000 * 1000 * 1000)
            {
                // more than 1GB
                unit = "GB";
                mod = Math.pow(1024, 3);
            }
            else if(bytes >= 1000 * 10)
            {
                // more than 0.01MB
                unit = "MB";
                mod = Math.pow(1024, 2);
            }
            else if(bytes > 10)
            {
                // more 0.01KB
                unit = "KB";
                mod = 1024;
            }
            sizeName = bytes == 1 ? bytes + unit : String.format(Locale.getDefault(), "%.2f", bytes / mod) + unit;
        }

        return sizeName;
    }
}
