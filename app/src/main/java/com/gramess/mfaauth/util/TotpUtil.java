package com.gramess.mfaauth.util;

import com.gramess.mfaauth.crypto.Base32;

import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class TotpUtil
{
    private final static int TIME_STEP = 30; // seconds

    /**
     * 生成Google Authenticator二维码URL
     *
     * @param secret  用于生成一次性密码（OTP）的密钥
     * @param account 用户账户名，将显示在Google Authenticator应用中
     * @param issuer  提供OTP服务的组织或应用名称
     * @return        格式化并编码后的Google Authenticator二维码URL字符串
     */
    public static String bindQrCode(String secret, String account, String issuer)
    {
        // otpauth://totp/{issuer}:{account}?secret={secret}&issuer={issuer}
        return String.format("otpauth://totp/%s?secret=%s&issuer=%s", UrlUtil.encode(issuer + ":" + account), UrlUtil.encode(secret), UrlUtil.encode(issuer)).replace("+", "%20");
    }

    /**
     * 根据密钥生成六位数的验证码
     *
     * @param secret 用于生成验证码的Base32编码密钥
     * @return       生成的六位数验证码字符串
     */
    public static String getCode(String secret)
    {
        try
        {
            // 生成基于时间的计数器值，每30秒变化一次
            byte[] data = new byte[8];
            long value = System.currentTimeMillis() / 1000 / 30;
            for(int i = 8; i-- > 0; value >>>= 8)
            {
                data[i] = (byte) value;
            }

            // 使用提供的密钥创建HMAC-SHA1签名密钥
            SecretKeySpec signKey = new SecretKeySpec(Base32.decode(secret), "HmacSHA1");
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signKey);
            byte[] hash = mac.doFinal(data);

            // 从HMAC哈希结果中提取4字节的动态截断哈希值
            int offset = hash[20 - 1] & 0xF;
            // We're using a long because Java hasn't got unsigned int.
            long truncatedHash = 0;
            for(int i = 0; i < 4; ++i)
            {
                truncatedHash <<= 8;
                // We are dealing with signed bytes:
                // we just keep the first byte.
                truncatedHash |= (hash[offset + i] & 0xFF);
            }

            // 将截断哈希值转换为6位十进制数字验证码
            truncatedHash &= 0x7FFFFFFF;
            truncatedHash %= 1000000;
            return String.format(Locale.getDefault(), "%06d", truncatedHash);
        }
        catch(Exception e)
        {
            return "------";
        }
    }

    /**
     * Get remaining seconds until next TOTP code
     */
    public static int getRemainingSeconds()
    {
        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        return TIME_STEP - (int) (currentTimeSeconds % TIME_STEP);
    }

    /**
     * Parse otpauth:// URI and extract token info
     * Format: otpauth://totp/{issuer}:{account}?secret={secret}&issuer={issuer}
     */
    public static String[] parseOtpauthUri(String uri)
    {
        if(uri == null || !uri.startsWith("otpauth://totp/"))
        {
            return null;
        }

        try
        {
            String[] parts = new String[4]; // name, account, secret, issuer

            String path = uri.substring("otpauth://totp/".length());
            int queryStart = path.indexOf('?');

            if(queryStart > 0)
            {
                String label = UrlUtil.decode(path.substring(0, queryStart));
                String query = path.substring(queryStart + 1);

                // Parse label: issuer:account or just account
                if(label.contains(":"))
                {
                    String[] labelParts = label.split(":", 2);
                    parts[0] = labelParts[0]; // issuer as name
                    parts[1] = labelParts[1]; // account
                }
                else
                {
                    parts[0] = label; // name
                    parts[1] = label; // account
                }

                // Parse query parameters
                String[] queryParams = query.split("&");
                for(String param : queryParams)
                {
                    String[] keyValue = param.split("=", 2);
                    if(keyValue.length == 2)
                    {
                        String key = keyValue[0];
                        String value = keyValue[1];

                        if("secret".equals(key))
                        {
                            // secret 可能经过 URL 编码（如填充符 %3D），先解码
                            parts[2] = UrlUtil.decode(value); // secret
                        }
                        else if("issuer".equals(key))
                        {
                            parts[3] = UrlUtil.decode(value); // issuer
                        }
                    }
                }

                if(parts[2] != null)
                {
                    // secret is required
                    return parts;
                }
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return null;
    }
}
