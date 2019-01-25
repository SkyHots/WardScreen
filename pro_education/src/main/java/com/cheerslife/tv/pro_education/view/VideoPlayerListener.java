package com.cheerslife.tv.pro_education.view;

import tv.danmaku.ijk.media.player.IMediaPlayer;

/**
 * Author:rent
 * date:2019/1/25
 * des:
 */
public interface VideoPlayerListener extends IMediaPlayer.OnPreparedListener,
        IMediaPlayer.OnCompletionListener, IMediaPlayer.OnBufferingUpdateListener
        , IMediaPlayer.OnSeekCompleteListener, IMediaPlayer.OnVideoSizeChangedListener
        , IMediaPlayer.OnErrorListener, IMediaPlayer.OnInfoListener, IMediaPlayer.OnTimedTextListener {
}
