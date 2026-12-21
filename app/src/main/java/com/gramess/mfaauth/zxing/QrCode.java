package com.gramess.mfaauth.zxing;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.Hashtable;

public final class QrCode
{
    private QrCode()
    {
        // 工具类，禁止实例化
    }

    /**
     * 生成1200*1200的二维码
     *
     * @param content 二维码的内容
     * @return
     */
    public static Bitmap encode(String content)
    {
        try
        {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
            // 编码 大写的UTF-8扫描出来的结果会带有\000026字符
            hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
            // 容错率
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            // 二维码边框宽度，这里文档说设置0-4
            hints.put(EncodeHintType.MARGIN, 1);

            int width = 1200;
            int margin = 40;

            // 生成bitMatrix
            BitMatrix bitMatrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, width - margin * 2, width - margin * 2, hints);
            // 根据width放大、缩小生成的二维码
            return toBitmap(bitMatrix, 0);
        }
        catch(Exception ignored)
        {}

        return null;
    }

    /**
     * BitMatrix 转 Bitmap（带 Margin）
     *
     * @param matrix 二维码/条码矩阵
     * @param margin 四周留白的像素值
     * @return Bitmap
     */
    private static Bitmap toBitmap(BitMatrix matrix, int margin)
    {
        // 获取矩阵中实际有数据的区域（去掉四周无用的空白）
        int[] rec = matrix.getEnclosingRectangle();
        if(rec == null)
        {
            return null;
        }

        // 最终的宽高 = 实际宽高 + 四周的 margin
        int resWidth = rec[2] + margin * 2;
        int resHeight = rec[3] + margin * 2;

        // 创建一个透明的 Bitmap
        Bitmap bitmap = Bitmap.createBitmap(resWidth, resHeight, Bitmap.Config.ARGB_8888);

        // 准备像素数组
        int[] pixels = new int[resWidth * resHeight];

        // 初始化所有像素为白色（背景）
        for(int i = 0; i < pixels.length; i++)
        {
            pixels[i] = Color.WHITE;
        }

        // 遍历矩阵，把黑点画上去
        for(int y = 0; y < rec[3]; y++)
        {
            for(int x = 0; x < rec[2]; x++)
            {
                // 判断原矩阵中该点是否为黑点
                // matrix.get() 的坐标要加上 rec[0] 和 rec[1] 偏移量
                if(matrix.get(x + rec[0], y + rec[1]))
                {
                    // 计算在目标 Bitmap 中的位置（加上 margin 边距）
                    int px = x + margin;
                    int py = y + margin;

                    // 将对应位置设为黑色
                    pixels[py * resWidth + px] = Color.BLACK;
                }
            }
        }

        // 将像素数组填入 Bitmap
        bitmap.setPixels(pixels, 0, resWidth, 0, 0, resWidth, resHeight);

        return bitmap;
    }
}
