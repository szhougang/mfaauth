package com.gramess.mfaauth.util;

public class VersionUtil
{
    /**
     * 版本比较
     *
     * @param version1 第一个版本号字符串，格式如"1.2.3"
     * @param version2 第二个版本号字符串，格式如"1.2.3"
     * @return 比较结果：-1表示version1小于version2，0表示两者相等，1表示version1大于version2
     * @throws IllegalArgumentException 当version1或version2为空时抛出异常
     */
    public static int compare(String version1, String version2)
    {
        if(version1 == null || version1.isEmpty())
        {
            throw new IllegalArgumentException("version1 不能为空");
        }

        if(version2 == null || version2.isEmpty())
        {
            throw new IllegalArgumentException("version2 不能为空");
        }

        // 按照点号分割版本号字符串
        String[] versionArr1 = version1.split("\\.");
        String[] versionArr2 = version2.split("\\.");
        int minLen = Math.min(versionArr1.length, versionArr2.length);

        // 逐个比较版本号的每个部分
        for(int i = 0; i < minLen; i++)
        {
            int num1 = Integer.parseInt(versionArr1[i]);
            int num2 = Integer.parseInt(versionArr2[i]);
            int compareResult = Integer.compare(num1, num2);
            if(compareResult != 0)
            {
                return compareResult;
            }
        }

        // 如果前面的部分都相等，则比较版本号的长度
        return Integer.compare(versionArr1.length, versionArr2.length);
    }
}
