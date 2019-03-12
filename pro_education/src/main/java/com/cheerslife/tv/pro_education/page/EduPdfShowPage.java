package com.cheerslife.tv.pro_education.page;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.download.DownloadManager;
import com.cheerslife.lib_common.download.OnDownloadListener;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.tv.pro_education.EduPageKey;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.event.PdfPageCallbackEvent;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.tv.pro_education.viewmodel.EduFileViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.github.barteksc.pdfviewer.PDFView;
import com.github.barteksc.pdfviewer.util.FitPolicy;
import com.shockwave.pdfium.util.SizeF;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

import static com.cheerslife.plat.Plat.DEFAULT_HOST;

public class EduPdfShowPage extends HeadPage {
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
    @BindView(R2.id.pdf_view)
    PDFView pdfView;
    @BindView(R2.id.pdf_view_size)
    TextView pdf_view_size;
    @BindView(R2.id.previous)
    FontIconView previous;
    @BindView(R2.id.next)
    FontIconView next;
    @BindView(R2.id.single_page)
    FontIconView singlePage;
    @BindView(R2.id.two_page)
    FontIconView twoPage;
    @BindView(R2.id.full_screen)
    FontIconView fullScreen;
    @BindView(R2.id.like)
    FontIconView like;
    @BindView(R2.id.like_count)
    TextView likeCount;
    Unbinder unbinder;
    private String filePath;
    int pageIndex = 0;

    EducationItem educationItem;
    private Handler mHandler;

    public static final String EXTRA_FILE_PATH = "extra_file_path";
    public static final String EXTRA_PAGE_INDEX = "extra_page_index";


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
    }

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
        initListener();
//
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (!TextUtils.isEmpty(eduId))
                    HttpRestCloudService.ModifyNursingEducationByReadNumber(eduId, new Callback() {
                        @Override
                        public void onSuccess(Object o) {
                            ToastUtils.showShort(new String("浏览次数增加"));
                            officeShowClickRate.setText(String.format("%s%s", getResources().getText(R.string.edu_downrate), String.valueOf(educationItem.edu.getBrowseTimes() + 1)));
                            HttpRestCloudService.findAllEducation(new RCRequest(Plat.OFFICEID), null);
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            ToastUtils.showShort(new String("浏览次数失败"));
                        }
                    });
            }
        }, 60 * 1000);
    }

    Timer timer;
    String eduId;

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
        eduId = educationItem.edu.getEducationID();
        updateView(educationItem);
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
        Glide.with(this).load(eduFileItem.getFileImg())
                .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                .into(officeShowFileImg);
        officeShowTitle.setText(eduFileItem.getTitle());
        officeShowUploader.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader), eduFileItem.getEducationScope()));
        officeShowClickRate.setText(String.format("%s%s", getResources().getText(R.string.edu_clickrate), String.valueOf(eduFileItem.edu.getBrowseTimes())));
        officeShowDownRate.setText(String.format("%s%s", getResources().getText(R.string.edu_downrate), String.valueOf(eduFileItem.edu.getPraiseTimes())));
        officeShowUploadTime.setText(String.format("%s%s", getResources().getText(R.string.edu_uploader_time), TimeUtils.dateFormat(eduFileItem.edu.getCreatetime(), "yyyy.MM.dd")));
        likeCount.setText(String.valueOf(eduFileItem.edu.getPraiseTimes()));
        if (eduFileItem.edu.getPdfUrl() != null && (eduFileItem.edu.getPdfUrl().lastIndexOf(".pdf") != -1
                || eduFileItem.edu.getPdfUrl().lastIndexOf(".PDF") != -1)) {
            initPdf(eduFileItem.edu);
        } else {
            EduFileViewModel.getPdfUrl(eduFileItem.edu.getEducationID(), eduFileItem.edu.getUrl(), new Callback<P_NurseEdu>() {
                @Override
                public void onSuccess(P_NurseEdu o) {
                    initPdf(o);
                }

                @Override
                public void onFailure(Throwable t) {
                    ToastUtils.showShort("文件解析失败");
                }
            });
        }
    }

    private void initPdf(P_NurseEdu edu) {
        String randomName = edu.getRandomName();
        if (StringUtils.isBlank(randomName)) {
            ToastUtils.showShort(new String("解析文档失败"));
            return;
        }
        DownloadManager.getInstance()
                .download(edu.getPdfUrl(),
                        randomName,
                        new OnDownloadListener() {
                            @Override
                            public void onStart() {
                                if (LogLevel.LOG3)
                                    Log.i(TAG, "onStart: ");
                            }

                            @Override
                            public void onProgressUpdated(int progress) {
                                pdf_view_size.post(() -> pdf_view_size.setText(progress + "%"));

                                if (LogLevel.LOG3)
                                    Log.i(TAG, "onProgressUpdated: " + progress);
                            }

                            @Override
                            public void onSuccess(String filePath) {
                                if (LogLevel.LOG3)
                                    Log.i(TAG, "onSuccess: " + filePath);
                                if (filePath != null) {
                                    int node = filePath.lastIndexOf(".pdf");
                                    if (node != -1 && FileUtils.getFileSize(filePath) > 0) {
                                        loadPdf(filePath, 0);
                                        pdf_view_size.post(() -> pdf_view_size.setVisibility(View.GONE));
                                        EduPdfShowPage.this.filePath = filePath;
                                        return;
                                    }
                                }
                                FileUtils.deleteFile(filePath);
                                pdf_view_size.post(() -> pdf_view_size.setText("加载pdf失败"));
                            }

                            @Override
                            public void onFailed(String reason) {
                                if (LogLevel.LOG3)
                                    Log.i(TAG, "onFailed: " + reason);
                            }
                        });
    }

    private void loadPdf(String filePath, int page) {
        pdfView.fromFile(new File(filePath))
                .enableSwipe(true)
                .defaultPage(page)
                .autoSpacing(true)
                .pageSnap(true)
                .enableAntialiasing(true)
                .pageFitPolicy(FitPolicy.WIDTH)
                .pageFling(true)
                .onPageChange((page1, pageCount) -> pageIndex = page1)
                .load();
    }

    private void initListener() {
        SizeF pageSize = pdfView.getPageSize(0);
        pageSize.getHeight();
        next.setOnClickListener(v -> {
            loadPdf(filePath, pageIndex + 1);
        });
        previous.setOnClickListener(v -> {
            loadPdf(filePath, pageIndex - 1);
        });
        fullScreen.setOnClickListener(v -> {
            if (StringUtils.isNotBlank(filePath)) {
                Bundle bundle = new Bundle();
                bundle.putString(EXTRA_FILE_PATH, filePath);
                bundle.putInt(EXTRA_PAGE_INDEX, pageIndex);
                UIService.getInstance().postPage(EduPageKey.EduPdfFullScreenPage, bundle);
            }
        });
        like.setOnClickListener(v -> likeLesson());
        likeCount.setOnClickListener(v -> likeLesson());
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
                ToastUtils.showShort("点赞成功");
                like.setIconColor(Color.RED);
                likeCount.setTextColor(Color.RED);
                likeCount.setText(String.valueOf(educationItem.getPraiseTimes() + 1));
                officeShowDownRate.setText(String.format("%s%s", getResources().getText(R.string.edu_downrate), String.valueOf(educationItem.edu.getPraiseTimes() + 1)));
            }

            @Override
            public void onFailure(Throwable t) {
                ToastUtils.showShort("操作失败");
            }
        });

    }

    private void backToPre() {
        if (getActivity() != null) {
            mHandler.post(() -> getActivity().onBackPressed());
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onReceiveResult(PdfPageCallbackEvent event) {
        Log.d(TAG, "onReceiveResult: " + event.getPageIndex());
        loadPdf(filePath, event.getPageIndex());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.edu_pdf_show_layout;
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
}
