package com.gramess.mfaauth.crypto;

import java.util.Arrays;

/**
 * RFC 4648 Base32 解码器（标准字母表 A-Z 2-7，'=' 为填充）。
 * otpauth:// 二维码中的 secret 即为 Base32 编码。
 */
public final class Base32
{
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private Base32()
    {
    }

    public static byte[] decode(String input)
    {
        if(input == null || input.isEmpty())
        {
            return new byte[0];
        }

        // 清理：去掉填充符、空格，统一大写
        String cleaned = input.replace("=", "").replace(" ", "").toUpperCase();

        int length = cleaned.length();
        int outputLength = length * 5 / 8;
        byte[] out = new byte[outputLength];

        int buffer = 0;
        int bitsLeft = 0;
        int index = 0;

        for(int i = 0; i < length; i++)
        {
            char c = cleaned.charAt(i);
            int val = ALPHABET.indexOf(c);
            if(val < 0)
            {
                throw new IllegalArgumentException("Invalid Base32 character: " + c);
            }
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if(bitsLeft >= 8)
            {
                out[index++] = (byte) (buffer >> (bitsLeft - 8));
                bitsLeft -= 8;
            }
        }

        return index == outputLength ? out : Arrays.copyOf(out, index);
    }
}
