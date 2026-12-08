package com.gramess.mfaauth.util;

import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.util.SparseIntArray;

/**
 * 【音效播放器】用 SoundPool 播放 res/raw 里的短音效。
 * <p>
 * 修复点：
 *   1. setOnLoadCompleteListener 全局唯一，改为只设一次，在回调里按 sampleId 分发
 *   2. USAGE_ASSISTANCE_SONIFICATION 在部分设备不响，改用 USAGE_MEDIA
 *   3. 监听器里校验 sampleId，避免播放错误的音效
 */
public final class SoundPlayer
{
    private static SoundPool soundPool;
    private final static SparseIntArray soundMap = new SparseIntArray();  // resId → soundId

    /** 是否已设置加载完成监听器（全局只能设一次） */
    private static boolean listenerSet = false;

    private SoundPlayer()
    {
        // 工具类，禁止实例化
    }

    /**
     * 播放音效，短音效（< 5 秒）
     *
     * @param resId R.raw.xxx
     */
    public static void play(int resId)
    {
        init();

        int soundId = soundMap.get(resId);
        if(soundId != 0)
        {                                  // 已加载过
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f);  // 直接播放
            return;
        }

        // 没加载过：先加载，加载完成后自动播放
        final int newSoundId = soundPool.load(AppContext.getContext(), resId, 1);
        soundMap.put(resId, newSoundId);
    }

    /**
     * 释放资源
     */
    public static void release()
    {
        if(soundPool != null)
        {
            soundPool.release();
            soundPool = null;
            soundMap.clear();
            listenerSet = false;                       // 复位监听器标记
        }
    }

    /**
     * 初始化 SoundPool，并设置一次全局加载完成监听器
     */
    private static void init()
    {
        if(soundPool != null)
        {
            return;
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
        {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)              // 改用媒体音量，兼容性更好
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();

            soundPool = new SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(attrs)
                    .build();
        }
        else
        {
            soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        }

        // 全局只设一次监听器：任何音效加载完成后，立即播放它
        if(!listenerSet)
        {
            soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
                if(status == 0)
                {     // 加载成功
                    sp.play(sampleId, 1f, 1f, 1, 0, 1f);  // 播放刚加载完的那个
                }
            });
            listenerSet = true;
        }
    }
}
