package com.cheerslife.tv.pro_education.page;

import android.app.Activity;
import android.content.Intent;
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
import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import io.vov.vitamio.MediaPlayer;
import io.vov.vitamio.Vitamio;
import io.vov.vitamio.widget.MediaController;
import io.vov.vitamio.widget.VideoView;

public class EduVideoShowPage123 extends HeadPage {
    private static final String TAG = "EduVideoShowPage";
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
    VideoView player;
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

    @Override
    protected void initWidget() {
        mHandler = new Handler();
        View rootView = getView();
        if (rootView != null) {
            rootView.setFocusable(true);
            rootView.setClickable(true);
        }
        Vitamio.isInitialized(getContext());
        initDefaultwidget();
        initView();
        initListener();
    }

    private void initListener() {

        like.setOnClickListener(v -> likeLesson());
        likeCount.setOnClickListener(v -> likeLesson());

        player.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                if (LogLevel.LOG3)
                    Log.i(TAG, "setOnErrorListener what " + what + "  extra " + extra);
                return false;
            }
        });

        player.setOnInfoListener(new MediaPlayer.OnInfoListener() {
            @Override
            public boolean onInfo(MediaPlayer mp, int what, int extra) {
                if (LogLevel.LOG3)
                    Log.i(TAG, "setOnInfoListener what " + what + "  extra " + extra);
                return false;
            }
        });
    }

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
                like.setIconColor(Color.RED);
                likeCount.setTextColor(Color.RED);
                likeCount.setText(String.valueOf(educationItem.getPraiseTimes() + 1));
                officeShowDownRate.setText(String.format("%s%s", getResources().getText(R.string.edu_downrate), String.valueOf(educationItem.edu.getPraiseTimes() + 1)));
            }

            @Override
            public void onFailure(Throwable t) {

            }
        });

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
                .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                .into(officeShowFileImg);
        officeShowTitle.setText(eduFileItem.getTitle());
        officeShowUploader.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader), eduFileItem.getEducationScope()));
        officeShowClickRate.setText(String.format("%s%s", getResources().getText(R.string.edu_clickrate), String.valueOf(eduFileItem.edu.getBrowseTimes())));
        officeShowDownRate.setText(String.format("%s%s", getResources().getText(R.string.edu_downrate), String.valueOf(eduFileItem.edu.getPraiseTimes())));
        officeShowUploadTime.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader_time), TimeUtils.dateFormat(eduFileItem.edu.getCreatetime(), "yyyy.MM.dd")));
        likeCount.setText(String.valueOf(eduFileItem.edu.getPraiseTimes()));

//        String url = "http://2449.vod.myqcloud.com/2449_22ca37a6ea9011e5acaaf51d105342e3.f20.mp4";
        String url = eduFileItem.getUrl();
        if (StringUtils.isNotBlank(url)) {
            player.setVideoPath(url);
            player.setMediaController(new MediaController(getActivity()));
            player.setHardwareDecoder(true);
            player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    // optional need Vitamio 4.0
                    mediaPlayer.setPlaybackSpeed(1.0f);
                    player.start();
                }
            });
            player.setVideoQuality(MediaPlayer.VIDEOQUALITY_HIGH); //清晰度设置高清
            player.setVolume(0.1f, 0.1f);//设置声音
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {

                @Override
                public void onCompletion(MediaPlayer mp) {
                    Log.d("vitamioproblem", "onCompletion");
                    //mp.seekTo(0);
                    player.stopPlayback();

                }
            });


        } else {
            ToastUtils.showShort(new String("视频地址错误"));
        }

    }

    @Override
    protected int getLayoutId() {
        return R.layout.edu_video_show_layout;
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

    public static final String FROM_ME = "fromVitamioInitActivity";

    public static final boolean checkVitamioLibs(Activity ctx) {
        if (!Vitamio.isInitialized(ctx) && !ctx.getIntent().getBooleanExtra(FROM_ME, false)) {
            Intent i = new Intent();
            i.setClassName(Vitamio.getVitamioPackage(), "io.vov.vitamio.activity.InitActivity");
            i.putExtras(ctx.getIntent());
            i.setData(ctx.getIntent().getData());
            i.putExtra("package", ctx.getPackageName());
            i.putExtra("className", ctx.getClass().getName());
            ctx.startActivity(i);
            ctx.finish();
            return false;
        }
        return true;
    }
}
