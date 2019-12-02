package com.cheerslife.pro_bed.view;

import android.media.AudioManager;
import android.media.MediaPlayer;
import android.util.Log;

import java.io.IOException;

public class MediaPlayerManager {
    private static MediaPlayer mMediaPlayer;

    private static boolean isPause;

    public interface Error{
        void onError(String msg);
    }

    //播放录音
    public static void playSound(String filePath, MediaPlayer.OnCompletionListener completionListener,
                                 Error errorListener) {
        try {
            if (mMediaPlayer == null) {
                mMediaPlayer = new MediaPlayer();
            /*//播放错误 防止崩溃
            mMediaPlayer.setOnErrorListener((mp, what, extra) -> {
                mMediaPlayer.reset();
                return false;
            });*/
            } else {
                mMediaPlayer.reset();
            }
            mMediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            if (completionListener != null)
                mMediaPlayer.setOnCompletionListener(completionListener);
            mMediaPlayer.setDataSource(filePath);
            mMediaPlayer.prepareAsync();
            mMediaPlayer.setOnPreparedListener(MediaPlayer::start);
        } catch (IOException e) {
            e.printStackTrace();
            errorListener.onError(e.getMessage());
            Log.e("playSound:", e.getMessage());
        }
    }


    /**
     * 如果 播放时间过长,如30秒
     * 用户突然来电话了,则需要暂停
     */
    public static void pause() {
        if (mMediaPlayer != null && mMediaPlayer.isPlaying()) {
            mMediaPlayer.pause();
            isPause = true;
        }
    }

    /**
     * 播放
     */
    public static void resume() {
        if (mMediaPlayer != null && isPause) {
            mMediaPlayer.start();
            isPause = false;
        }
    }

    /**
     * activity 被销毁  释放
     */
    public static void release() {
        if (mMediaPlayer != null) {
            mMediaPlayer.release();
            mMediaPlayer = null;
        }
    }
} 