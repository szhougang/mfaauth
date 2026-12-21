package com.gramess.mfaauth.util;

import androidx.annotation.NonNull;

import com.gramess.mfaauth.R;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

public final class ExceptionHandler
{
    private ExceptionHandler()
    {
        // 工具类，禁止实例化
    }

    /**
     * 把网络/IO 异常翻译成用户看得懂的提示。
     * <p>
     * 原始异常信息（如 "Unable to resolve host xxx"）只写日志，不放进响应体。
     */
    public static String describeError(@NonNull Exception e)
    {
        // 已经是给用户看的文案，直接用
        if(e instanceof RuntimeException)
        {
            return e.getMessage() == null ? AppContext.getString(R.string.msg_err_host) : e.getMessage();
        }

        // DNS 解析失败 / 连不上主机
        if(e instanceof UnknownHostException || e instanceof ConnectException)
        {
            // 区分"根本没网"和"有网但服务器不通"
            return AppContext.getString(NetworkUtil.isAvailable() ? R.string.msg_err_host : R.string.msg_err_no_network);
        }

        // 连接超时、读超时
        if(e instanceof SocketTimeoutException)
        {
            return AppContext.getString(R.string.msg_err_timeout);
        }

        // 网络中断、连接被重置；响应体读到一半断开
        if(e instanceof SocketException || e instanceof EOFException)
        {
            return AppContext.getString(R.string.msg_err_no_network);
        }

        // 存储 / 写文件失败
        if(e instanceof FileNotFoundException || e instanceof SecurityException)
        {
            return AppContext.getString(R.string.msg_err_storage);
        }

        // URL 写错（协议不合法、含非法字符等）等其余情况：通用文案，细节看日志
        return AppContext.getString(R.string.msg_err_unknown);
    }
}
