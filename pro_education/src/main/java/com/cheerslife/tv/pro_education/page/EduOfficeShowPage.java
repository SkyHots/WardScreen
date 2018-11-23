package com.cheerslife.tv.pro_education.page;

import android.annotation.SuppressLint;
import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.os.Environment;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.lib_common.view.X5WebView;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EduFileItem;
import com.cheerslife.tv.pro_education.viewmodel.EduFileViewModel;
import com.cheerslife.utils.api.ToastUtils;
import com.tencent.smtt.sdk.TbsReaderView;


import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/11/19
 * des:
 */
public class EduOfficeShowPage extends HeadPage {
    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }

    @BindView(R2.id.office_show_fileImg)
    RoundImageView office_show_fileImg;
    @BindView(R2.id.office_show_title)
    TextView office_show_title;
    @BindView(R2.id.office_show_uploader)
    TextView office_show_uploader;
    @BindView(R2.id.office_show_clickRate)
    TextView office_show_clickRate;
    @BindView(R2.id.office_show_downRate)
    TextView office_show_downRate;
    @BindView(R2.id.office_show_uploadTime)
    TextView office_show_uploadTime;
    @BindView(R2.id.office_show_phraisenum)
    TextView office_show_phraisenum;

    @BindView(R2.id.office_show_webview)
    RelativeLayout office_show_webview;


    @Override
    protected int getLayoutId() {
        return R.layout.edu_office_show;
    }

    @Override
    protected void initWidget() {
        Bundle bundle = getArguments();
        if (bundle == null)
            return;
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(EduOfficeShowPage.this, mRootView);
        }
        String id = bundle.getString("id");
        initViewModel(id);
        initDefaultwidget();
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);
        updateView(eduFileViewModel.getById(id));
        String path = Environment.getExternalStorageDirectory().getPath().concat(File.separator)
                .concat("File_f8c206fe-a780-4082-8568-50608fc8c03d.pdf");
        File file = new File(path);
//        if (file.exists())
//            updateX5WebView(path);
    }

    private void initViewModel(String id) {
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);
        eduFileViewModel.getCurrentItem(id).observe(this, new Observer<EduFileItem>() {
            @Override
            public void onChanged(@Nullable EduFileItem eduFileItem) {
                updateView(eduFileItem);
            }
        });

    }

    private void updateView(EduFileItem eduFileItem) {
        Glide.with(EduOfficeShowPage.this).load(eduFileItem.getFileImgUrl())
                .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                .into(office_show_fileImg);
        office_show_title.setText(eduFileItem.getName());
        office_show_uploader.setText(getResources().getText(R.string.edu_uploader) + eduFileItem.getDoctorName());
        office_show_clickRate.setText(getResources().getText(R.string.edu_clickrate) + String.valueOf(eduFileItem.getBrowseTimes()));
        office_show_downRate.setText(getResources().getText(R.string.edu_downrate) + "0");
        office_show_uploadTime.setText(getResources().getText(R.string.edu_uploader_time) + "0");
        office_show_phraisenum.setText(String.valueOf(eduFileItem.getPraiseTimes()));
    }

    private void updateX5WebView(String path) {
        if (new X5WebView(getActivity()).getX5WebViewExtension() != null)
            ToastUtils.showShort(new String("不为null则支持x5内核"));

        readerView = new TbsReaderView(getActivity(), new TbsReaderView.ReaderCallback() {
            @Override
            public void onCallBackAction(Integer integer, Object o, Object o1) {

            }
        });
        office_show_webview.addView(readerView, new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                RelativeLayout.LayoutParams.MATCH_PARENT));

        Bundle bundle = new Bundle();
        //文件路径
        bundle.putString("filePath", path);
        //临时文件的路径，必须设置，否则会报错
        bundle.putString("tempPath", Environment.getExternalStorageDirectory().getAbsolutePath() + "tencentTBS");
        //准备
        boolean result = readerView.preOpen(getFileType(path), false);
        if (result) {
            //预览文件
            readerView.openFile(bundle);
        }

    }

    private String getFileType(String path) {
        String str = "";

        if (TextUtils.isEmpty(path)) {
            return str;
        }
        int i = path.lastIndexOf('.');
        if (i <= -1) {
            return str;
        }
        str = path.substring(i + 1);
        return str;
    }

    TbsReaderView readerView;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (readerView != null)
            readerView.onStop();
    }
}
