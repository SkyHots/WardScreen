package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.bumptech.glide.GlideContext;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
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
        P_Patient patient = viewModel.getPatient(UUID);
        viewModel.getPatientRecords(patient.getInHosID(), null);
        test();
    }

    @BindView(R2.id.list_item_content)
    LinearLayout list_item_content;
    @BindView(R2.id.list_item_title)
    LinearLayout list_item_title;

    @Override
    protected int getLayoutId() {
        return R.layout.pat_patient_detail_nurse;
    }

    String[][] data = new String[][]{
            {"记录时间", "护理人员", "呼吸", "总分", "意识", "瞳孔大小（右）", "血压", "舒张压", "神智", "出量时间", "深静脉血栓", "瞳孔对光反应", "药物治疗"}
            , {"2015-05-19 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-23 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-21 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}

            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}
            , {"2015-05-29 12:00:00", "王康扬", "40", "4", "清醒", "50", "120/80", "120", "淡漠", "320", "8分", "灵敏+", "（甘舒霖R）重组人胰岛素注射液（1支/单位）10单位 皮下注射"}


    };

    void test() {
        updatrListview();
    }

    private void updatrListview() {
        if (data == null)
            return;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                dtp(25));
        for (int index = 0; index < data.length; index++) {
            if (data[index] == null)
                continue;
            LinearLayout layout = new LinearLayout(getContext());
            layout.setPadding(dtp(5), 0, dtp(5), 0);
            if (index == 0)
                layout.setBackgroundColor(getResources()
                        .getColor(R.color.libui_bg203, null));
            else if (index % 2 == 0) {
                layout.setBackgroundColor(getResources()
                        .getColor(R.color.libui_bg204, null));
            } else {
                layout.setBackgroundColor(getResources()
                        .getColor(R.color.libui_106, null));
            }

            for (String content : data[index]) {
                LinearLayout.LayoutParams params1 = new LinearLayout.LayoutParams(params);
                params1.gravity = Gravity.CENTER_VERTICAL;
                TextView textView = new TextView(getContext());
                textView.setLayoutParams(params1);
                textView.setGravity(Gravity.CENTER);
                textView.setMinWidth(dtp(60));
                textView.setTextSize(11);
                textView.setText(content);
                layout.addView(textView);
            }
            if (index == 0)
                list_item_title.addView(layout,0);
            else
                list_item_content.addView(layout);
            if(index==1)
                layout.getViewTreeObserver().addOnGlobalLayoutListener(drawListener);
        }
    }

    ViewTreeObserver.OnGlobalLayoutListener drawListener= new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            list_item_content.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            if(list_item_content.getChildCount()>0){
                LinearLayout contentlayout= (LinearLayout) list_item_content.getChildAt(0);
                LinearLayout titlelayout= (LinearLayout) list_item_title.getChildAt(0);
                for(int j=0;j<contentlayout.getChildCount();j++){
                    TextView textView= (TextView) contentlayout.getChildAt(j);
                    int wid_wpec =View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
                    int hei_spec =View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED);
                    textView.measure(wid_wpec,hei_spec);
                    int height=textView.getMeasuredHeight();
                    int width=textView.getMeasuredWidth();

                    int w=textView.getWidth();
                    int h=textView.getHeight();
                    LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(textView.getMeasuredWidth(),
                            textView.getMeasuredHeight());
                    ((TextView)titlelayout.getChildAt(j)).setLayoutParams(params);
                }
            }
        }
    };

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }
}
