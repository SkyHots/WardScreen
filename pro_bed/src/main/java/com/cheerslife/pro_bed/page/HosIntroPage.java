package com.cheerslife.pro_bed.page;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_bed.R;

/**
 * Author:rent
 * date:2019/7/16
 * des:
 */
public class HosIntroPage extends BaseFragment {
    private View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            LinearLayout layout = (LinearLayout) v.getParent();
            for (int index = 0; index < layout.getChildCount(); index++) {
                View view = layout.getChildAt(index);
                if (view instanceof TextView) {
                    if (v == view)
                        ((TextView) view).setTextColor(Color.parseColor("#0086CD"));
                    else
                        ((TextView) view).setTextColor(getResources().getColor(R.color.libui_White));
                }
            }
        }
    };

    @Override
    protected void initWidget() {
        mRootView.findViewById(R.id.hospital_beddoc).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_bednurse).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_hosintro).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_introoffice).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_eva).setOnClickListener(listener);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_hospitalintro_page;
    }
}
