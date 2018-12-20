package com.cheerslife.tv.pro_education.page;

import android.graphics.PorterDuff;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.utils.api.TimeUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import cn.jzvd.JzvdStd;

import static cn.jzvd.Jzvd.CURRENT_STATE_PAUSE;
import static cn.jzvd.Jzvd.CURRENT_STATE_PLAYING;

public class EduVideoShowPage extends HeadPage {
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
    JzvdStd player;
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

    @Override
    protected void initWidget() {
        View rootView = getView();
        if (rootView != null) {
            rootView.setFocusable(true);
            rootView.setClickable(true);
        }
        initDefaultwidget();
        initView();
        initListener();
    }

    private void initListener() {
        fullScreen.setOnClickListener(v -> player.startWindowFullscreen());
        videoSeek.setOnSeekBarChangeListener(player);
        player.setOnProgressListener(progress -> {
            videoPlayerTime.setText(player.getCurrentTimeText());
            videoSeek.setProgress(progress);
        });

        playOrPause.setOnClickListener(v -> {
            if (player.isPlaying()) {
                player.pause();
            } else {
                player.resume();
            }
        });

        player.setOnPlayerStateListener(state -> {
            switch (state) {
                case CURRENT_STATE_PAUSE:
                    playOrPause.setIcon("&#xe98d;");
                    break;
                case CURRENT_STATE_PLAYING:
                    playOrPause.setIcon("&#xe951;");
                    break;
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
        EducationItem item = bundle.getParcelable("eduFileItem");
        if (item == null) {
            Log.w(TAG, "initView: the EducationItem is null, back");
            backToPre();
            return;
        }
        updateView(item);
        setSeekBarStyle();
    }

    private void setSeekBarStyle() {
        int color = getResources().getColor(R.color.edu_a2_grey);
        videoSeek.getThumb().setColorFilter(color, PorterDuff.Mode.SRC_ATOP);
        videoSeek.getProgressDrawable().setColorFilter(color, PorterDuff.Mode.SRC_ATOP);
    }

    private void updateView(EducationItem eduFileItem) {
        Glide.with(this).load("http://192.168.2.250:802" + eduFileItem.getFileImg())
                .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                .into(officeShowFileImg);
        officeShowTitle.setText(eduFileItem.getTitle());
        officeShowUploader.setText(getResources().getText(R.string.edu_uploader) + eduFileItem.getDocNmae());
        officeShowClickRate.setText(getResources().getText(R.string.edu_clickrate) + String.valueOf(eduFileItem.edu.getBrowseTimes()));
        officeShowDownRate.setText(getResources().getText(R.string.edu_downrate) + "0");
        officeShowUploadTime.setText(getResources().getText(R.string.edu_uploader_time) + TimeUtils.dateFormat(eduFileItem.edu.getModifyTime(), "yyyy.MM.dd"));
        likeCount.setText(String.valueOf(eduFileItem.edu.getPraiseTimes()));

        String url = "http://2449.vod.myqcloud.com/2449_22ca37a6ea9011e5acaaf51d105342e3.f20.mp4";
//        String url = "http://192.168.2.250:802" + eduFileItem.getUrl();

        player.setUp(url, "", JzvdStd.SCREEN_WINDOW_NORMAL);
        player.startVideo();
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
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }

    private void backToPre() {
        if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }
}
