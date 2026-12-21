package com.gramess.mfaauth.util;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;

public final class StreamUtil
{
    /**
     * 关闭输入流
     * 指向内存的流可以不用关闭，指向硬盘/网络等外部资源的流需要关闭
     *
     * @param streams
     */
    public static void close(InputStream... streams)
    {
        for(InputStream stream : streams)
        {
            if(stream == null)
            {
                continue;
            }

            try
            {
                stream.close();
            }
            catch(Exception ignored)
            {}
        }
    }

    /**
     * 关闭输出流
     * 指向内存的流可以不用关闭，指向硬盘/网络等外部资源的流需要关闭
     *
     * @param streams
     */
    public static void close(OutputStream... streams)
    {
        for(OutputStream stream : streams)
        {
            if(stream == null)
            {
                continue;
            }

            try
            {
                stream.close();
            }
            catch(Exception ignored)
            {}
        }
    }

    public static void close(Reader... readers)
    {
        for(Reader reader : readers)
        {
            if(reader == null)
            {
                continue;
            }

            try
            {
                reader.close();
            }
            catch(Exception ignored)
            {}
        }
    }
}
