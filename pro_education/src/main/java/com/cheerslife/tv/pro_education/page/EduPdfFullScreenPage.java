package com.cheerslife.tv.pro_education.page;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.event.PdfPageCallbackEvent;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.utils.third.EventUtils;
import com.github.barteksc.pdfviewer.PDFView;
import com.github.barteksc.pdfviewer.listener.OnPageChangeListener;
import com.github.barteksc.pdfviewer.util.FitPolicy;

import org.greenrobot.eventbus.EventBus;

import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

import static com.cheerslife.tv.pro_education.page.EduPdfShowPage.EXTRA_FILE_PATH;
import static com.cheerslife.tv.pro_education.page.EduPdfShowPage.EXTRA_PAGE_INDEX;

public class EduPdfFullScreenPage extends BaseFragment {
    @BindView(R2.id.pdf_view)
    PDFView pdfView;
    @BindView(R2.id.exit_full_screen)
    FontIconView exitFullScreen;
    Unbinder unbinder;

    private String filePath;
    private int pageIndex;

    @Override
    protected void initWidget() {
        initData();
        initPdf();
        initListener();
    }

    private void initListener() {
        exitFullScreen.setOnClickListener(v -> backToPre());
    }

    private void initPdf() {
        pdfView.fromFile(new File(filePath))
                .enableSwipe(true)
                .defaultPage(pageIndex)
                .autoSpacing(true)
                .pageSnap(true)
                .enableAntialiasing(true)
                .pageFitPolicy(FitPolicy.WIDTH)
                .pageFling(true)
                .onPageChange((page, pageCount) -> pageIndex = page)
                .load();
    }

    private void initData() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            backToPre();
            return;
        }
        filePath = arguments.getString(EXTRA_FILE_PATH);
        pageIndex = arguments.getInt(EXTRA_PAGE_INDEX);
    }

    private void backToPre() {
        if (getActivity() != null) {
            EventUtils.postEvent(new PdfPageCallbackEvent(pageIndex));
            getActivity().onBackPressed();
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.edu_pdf_full_screen_layout;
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
