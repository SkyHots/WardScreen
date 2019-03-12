package com.cheerslife.tv.pro_education.page;

import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.tv.pro_education.view.MediaController;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.pili.pldroid.player.PLOnBufferingUpdateListener;
import com.pili.pldroid.player.PLOnCompletionListener;
import com.pili.pldroid.player.PLOnErrorListener;
import com.pili.pldroid.player.widget.PLVideoTextureView;
import com.pili.pldroid.player.widget.PLVideoView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import fm.jiecao.jcvideoplayer_lib.JCVideoPlayerStandard;


public class EduANVideoShowPage extends HeadPage {
    @BindView(R2.id.office_show_fileImg)
    RoundImageView officeShowFileImg;
    @BindView(R2.id.office_show_title)
    TextView officeShowTitle;
    @BindView(R2.id.office_show_uploader)
    TextView officeShowUploader;
    @BindView(R2.id.office_show_clickRate)
    TextView officeShowClickRate;
    @BindView(R2.id.office_show_downRate)
    TextView officeShowDownRate;
    @BindView(R2.id.office_show_uploadTime)
    TextView officeShowUploadTime;
    @BindView(R2.id.player)
    PLVideoTextureView player;
    @BindView(R2.id.play_or_pause)
    FontIconView playOrPause;
    @BindView(R2.id.video_seek)
    SeekBar videoSeek;
    @BindView(R2.id.video_player_time)
    TextView videoPlayerTime;
    @BindView(R2.id.full_screen)
    FontIconView fullScreen;
    @BindView(R2.id.like)
    FontIconView like;
    @BindView(R2.id.like_count)
    TextView likeCount;
    Unbinder unbinder;

    EducationItem educationItem;

    private Handler mHandler;
    private MediaController mMediaController;
    private boolean mIsLiveStreaming = true;

    @Override
    protected void initWidget() {
        mHandler = new Handler();
        View rootView = getView();
        if (rootView != null) {
            rootView.setFocusable(true);
            rootView.setClickable(true);
        }
        initDefaultwidget();
        initView();
//        initListener();
    }

    private MediaController.OnClickSpeedAdjustListener mOnClickSpeedAdjustListener = new MediaController.OnClickSpeedAdjustListener() {
        @Override
        public void onClickNormal() {
            // 0x0001/0x0001 = 2
            player.setPlaySpeed(0X00010001);
        }

        @Override
        public void onClickFaster() {
            // 0x0002/0x0001 = 2
            player.setPlaySpeed(0X00020001);
        }

        @Override
        public void onClickSlower() {
            // 0x0001/0x0002 = 0.5
            player.setPlaySpeed(0X00010002);
        }
    };

    private PLOnErrorListener mOnErrorListener = new PLOnErrorListener() {
        @Override
        public boolean onError(int errorCode) {
            Log.e(TAG, "Error happened, errorCode = " + errorCode);
            switch (errorCode) {
                case PLOnErrorListener.ERROR_CODE_IO_ERROR:
                    /**
                     * SDK will do reconnecting automatically
                     */
                    Log.e(TAG, "IO Error!");
                    return false;
                case PLOnErrorListener.ERROR_CODE_OPEN_FAILED:
                    break;
                case PLOnErrorListener.ERROR_CODE_SEEK_FAILED:
                    return true;
                case PLOnErrorListener.ERROR_CODE_CACHE_FAILED:
                    break;
                default:
                    break;
            }
            return true;
        }
    };

    private PLOnBufferingUpdateListener mOnBufferingUpdateListener = new PLOnBufferingUpdateListener() {
        @Override
        public void onBufferingUpdate(int precent) {
            Log.i(TAG, "onBufferingUpdate: " + precent);
        }
    };

    private PLOnCompletionListener mOnCompletionListener = new PLOnCompletionListener() {
        @Override
        public void onCompletion() {
            Log.i(TAG, "Play Completed !");
            if (!mIsLiveStreaming) {
                mMediaController.refreshProgress();
            }
            //finish();
        }
    };
//    private void initListener() {
//        fullScreen.setOnClickListener(v -> {
//            if (ButtonUtils.isButtonLock())
//                return;
//            if (player.isPlayingOrPause()) {
//                player.startWindowFullscreen();
//            }
//
//        });
//        videoSeek.setOnSeekBarChangeListener(player);
//        player.setOnProgressListener(progress -> {
//            if (player != null) {
//                videoPlayerTime.setText(player.getCurrentTimeText());
//                videoSeek.setProgress(progress);
//            }
//        });
//
//        playOrPause.setOnClickListener(v -> {
//            if (player.isPlaying()) {
//                try{
//                    player.pause();
//                }catch (Exception e){
//                    ToastUtils.showShort(new String("视频异常"));
//                }
//
//            } else {
//                player.resume();
//            }
//        });
//
//        player.setOnPlayerStateListener(state -> {
//            switch (state) {
//                case CURRENT_STATE_PAUSE:
//                    playOrPause.setIcon("&#xe98d;");
//                    break;
//                case CURRENT_STATE_PLAYING:
//                    playOrPause.setIcon("&#xe951;");
//                    break;
//            }
//        });
//        like.setOnClickListener(v -> likeLesson());
//        likeCount.setOnClickListener(v -> likeLesson());
//    }

    private boolean isLiked = false;

    private void likeLesson() {
        if (isLiked) {
            Log.w(TAG, "likeLesson: already had like this lesson.");
            return;
        }
        isLiked = true;
        HttpRestCloudService.likeEduLesson(educationItem.edu.getEducationID(), new Callback() {
            @Override
            public void onSuccess(Object o) {
                ToastUtils.showShort(new String("点赞成功！"));
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });
        like.setIconColor(Color.RED);
        likeCount.setTextColor(Color.RED);
        likeCount.setText(String.valueOf(educationItem.getPraiseTimes() + 1));
    }

    private void initView() {
        Bundle bundle = getArguments();
        if (bundle == null) {
            Log.w(TAG, "initView: the bundle is null, back");
            backToPre();
            return;
        }
        educationItem = bundle.getParcelable("eduFileItem");
        if (educationItem == null) {
            Log.w(TAG, "initView: the EducationItem is null, back");
            backToPre();
            return;
        }
        updateView(educationItem);
        setSeekBarStyle();
    }

    private void setSeekBarStyle() {
        int color = getResources().getColor(R.color.edu_a2_grey);
        videoSeek.getThumb().setColorFilter(color, PorterDuff.Mode.SRC_ATOP);
        videoSeek.getProgressDrawable().setColorFilter(color, PorterDuff.Mode.SRC_ATOP);
    }

    private void updateView(EducationItem eduFileItem) {
//        if (eduFileItem.edu == null || eduFileItem.doctor == null) {
//            Log.w(TAG, "updateView: the data's edu or doctor is null");
//            backToPre();
//            return;
//        }
        if (eduFileItem.edu == null) {
            Log.w(TAG, "updateView: the data's edu or doctor is null");
            backToPre();
            return;
        }
        //"http://192.168.2.250:802" +
        Glide.with(this).load(eduFileItem.getFileImg())
                .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                .into(officeShowFileImg);
        officeShowTitle.setText(eduFileItem.getTitle());
        officeShowUploader.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader), eduFileItem.getDocNmae()));
        officeShowClickRate.setText(String.format("%s%s", getResources().getText(R.string.edu_clickrate), String.valueOf(eduFileItem.edu.getBrowseTimes())));
        officeShowDownRate.setText(String.format("%s0", getResources().getText(R.string.edu_downrate),String.valueOf(eduFileItem.edu.getPraiseTimes())));
        officeShowUploadTime.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader_time), TimeUtils.dateFormat(eduFileItem.edu.getCreatetime(), "yyyy.MM.dd")));
        likeCount.setText(String.valueOf(eduFileItem.edu.getPraiseTimes()));

//        String url = "http://2449.vod.myqcloud.com/2449_22ca37a6ea9011e5acaaf51d105342e3.f20.mp4";
        String url = eduFileItem.getUrl();
        if (StringUtils.isNotBlank(url)) {
            player.setVideoPath(url);
            mMediaController = new MediaController(getActivity());
            mMediaController.setOnClickSpeedAdjustListener(mOnClickSpeedAdjustListener);
            player.setLooping(true);
            player.setMediaController(mMediaController);
            player.setOnBufferingUpdateListener(mOnBufferingUpdateListener);
            player.setOnCompletionListener(mOnCompletionListener);
            player.setOnErrorListener(mOnErrorListener);
            player.start();
        } else {
            ToastUtils.showShort(new String("视频地址错误"));
        }

    }

    @Override
    protected int getLayoutId() {
        return R.layout.edu_video_show_layout_plv;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // TODO: inflate a fragment view
        View rootView = super.onCreateView(inflater, container, savedInstanceState);
        unbinder = ButterKnife.bind(this, rootView);
        return rootView;
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }

    private void backToPre() {
        ToastUtils.showShort(new String("请选择正确视频"));
        UIService.getInstance().popBack();
    }
}
