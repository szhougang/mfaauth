package com.gramess.mfaauth.util;

import android.content.Intent;
import android.net.Uri;

public final class ApkInstaller
{
    private ApkInstaller()
    {
        // 工具类，禁止实例化
    }

    /**
     * 安装apk包
     *
     * @param apkUri
     */
    public static void install(Uri apkUri)
    {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        AppContext.startActivity(intent);
    }
}
