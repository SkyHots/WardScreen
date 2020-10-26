package com.cheerslife.pro_bed.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.cheerslife.pro_bed.BedPageKey;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;

/**
 * Author:rent
 * date:2019/7/16
 * des:
 */
public class BedMainView extends FrameLayout {
    public BedMainView(Context context) {
        super(context);
        init();
    }

    public BedMainView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BedMainView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    /*public BedMainView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }
*/
    private void init() {
        LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_layout_append,
                null, false);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        this.addView(layout, params);
        findViewById(R.id.main_propa).setOnClickListener(v -> {
            UIService.getInstance().postPage(BedPageKey.ProeduPage);
        });
        findViewById(R.id.main_hospital_office).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                UIService.getInstance().postPage(BedPageKey.HosIntroPage);
            }
        });
        findViewById(R.id.family_order).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: 2020/10/26 家属点餐
                UIService.getInstance().postPage(BedPageKey.CallPage);
            }
        });
        findViewById(R.id.main_cost_list).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                //花费清单
                UIService.getInstance().postPage(BedPageKey.CostListPage);
            }
        });
        findViewById(R.id.main_patient_task).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                //花费清单
                UIService.getInstance().postPage(BedPageKey.PatientTaskPage);
            }
        });
    }
}
