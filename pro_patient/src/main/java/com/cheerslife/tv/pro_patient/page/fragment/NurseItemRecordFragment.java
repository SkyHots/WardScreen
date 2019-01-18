package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.bumptech.glide.GlideContext;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/12/14
 * des:
 */
public class NurseItemRecordFragment extends BaseFragment {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID).removeObservers(this);
    }

    private int UUID;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NurseItemRecordFragment.this, mRootView);
        }
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");

        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID).observe(this, patientDetail -> {
            P_Patient patient = patientDetail.patient;
            viewModel.getPatientRecords(patient.getInHosID(), new Callback<String[][]>() {
                @Override
                public void onSuccess(String[][] strings) {
                    View view = list_item_title.getChildAt(0);
                    if (view instanceof LinearLayout)
                        list_item_title.removeViewAt(0);
                    list_item_content.removeAllViews();
                    updatrListview(strings);
                }

                @Override
                public void onFailure(Throwable t) {
                }
            });
        });
    }

    @BindView(R2.id.list_item_content)
    LinearLayout list_item_content;
    @BindView(R2.id.list_item_title)
    LinearLayout list_item_title;

    @Override
    protected int getLayoutId() {
        return R.layout.pat_patient_detail_nurse;
    }


    private void updatrListview(String[][] data) {
        if (data == null)
            return;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                dtp(25));
        for (int index = 0; index < data.length; index++) {
            if (data[index] == null)
                continue;
            LinearLayout layout = new LinearLayout(getContext());
            layout.setPadding(dtp(5), 0, dtp(5), 0);
            if (index == 0) {
                layout.setLayoutParams(params);
                layout.setGravity(Gravity.CENTER_VERTICAL);
                layout.setBackground(getResources().getDrawable(R.drawable.pat_patient_docadvice_titlebg, null));
            } else if (index % 2 == 0) {
                layout.setBackgroundColor(Color.parseColor("#EDEFF7"));
            } else {
                layout.setBackgroundColor(Color.parseColor("#F8F8F8"));
            }

            for (String content : data[index]) {
                LinearLayout.LayoutParams params1 = new LinearLayout.LayoutParams(params);
                params1.gravity = Gravity.CENTER_VERTICAL;
                TextView textView = new TextView(getContext());
                textView.setLayoutParams(params1);
                textView.setGravity(Gravity.CENTER);
                textView.setMinWidth(dtp(60));
                textView.setTextSize(8);
                textView.setTextColor(getResources().getColor(R.color.libui_text002, null));
                textView.setText(content);
                layout.addView(textView);
            }
            if (index == 0)
                list_item_title.addView(layout, 0);
            else
                list_item_content.addView(layout);
            if (index == 1)
                layout.getViewTreeObserver().addOnGlobalLayoutListener(drawListener);
        }
    }

    ViewTreeObserver.OnGlobalLayoutListener drawListener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            if (list_item_content == null)
                return;
            list_item_content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            if (list_item_content.getChildCount() > 0) {
                LinearLayout titlelayout = (LinearLayout) list_item_title.getChildAt(0);
                String[] measure = new String[titlelayout.getChildCount()];
                for (int i = 0; i < list_item_content.getChildCount(); i++) {
                    LinearLayout contentlayout = (LinearLayout) list_item_content.getChildAt(i);
                    for (int j = 0; j < contentlayout.getChildCount(); j++) {
                        TextView textView = (TextView) contentlayout.getChildAt(j);
                        int wid_wpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                        int hei_spec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                        textView.measure(wid_wpec, hei_spec);
                        int height = textView.getMeasuredHeight();
                        int width = textView.getMeasuredWidth();
                        int w = textView.getWidth();
                        int h = textView.getHeight();
                        if (StringUtils.isBlank(measure[j]) || width > Integer.parseInt(measure[j].split(",")[0])) {
                            measure[j] = width + "," + height;
                        }
                    }
                }
                for (int n = 0; n < titlelayout.getChildCount(); n++) {
                    int width = Integer.parseInt(measure[n].split(",")[0]);
                    int height = Integer.parseInt(measure[n].split(",")[1]);
                    LinearLayout.LayoutParams params = null;
                    if (width == 0)
                        params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                    else {
                        params = new LinearLayout.LayoutParams(width,
                                height);
                    }
                    ((TextView) titlelayout.getChildAt(n)).setLayoutParams(params);
                }
            }
        }
    };

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }
}
