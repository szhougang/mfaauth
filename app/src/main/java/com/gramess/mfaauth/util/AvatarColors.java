package com.gramess.mfaauth.util;

import java.util.Random;

/**
 * 头像底色调色板：20 个固定颜色，新增令牌时随机取一个并写入数据库
 */
public final class AvatarColors
{
    /** 20 个头像底色（ARGB） */
    private final static int[] COLORS = {
            0xFFE57373, // 浅红
            0xFFF06292, // 粉红
            0xFFBA68C8, // 紫
            0xFF9575CD, // 深紫
            0xFF7986CB, // 靛蓝
            0xFF64B5F6, // 蓝
            0xFF4FC3F7, // 天蓝
            0xFF4DD0E1, // 青
            0xFF4DB6AC, // 蓝绿
            0xFF81C784, // 绿
            0xFFAED581, // 黄绿
            0xFFFFD54F, // 黄
            0xFFFFB74D, // 橙黄
            0xFFFF8A65, // 橙
            0xFFFF7043, // 深橙
            0xFFD4E157, // 柠檬绿
            0xFFFFD180, // 浅橙
            0xFFF48FB1, // 浅粉
            0xFF90A4AE, // 蓝灰
            0xFFA1887F  // 棕
    };

    private AvatarColors()
    {
        // 工具类，禁止实例化
    }

    /**
     * 随机取一个头像颜色
     */
    public static int random()
    {
        return COLORS[new Random().nextInt(COLORS.length)];
    }
}
