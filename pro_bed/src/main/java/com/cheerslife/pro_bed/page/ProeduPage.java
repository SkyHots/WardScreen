package com.cheerslife.pro_bed.page;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;

/**
 * Author:rent
 * date:2019/7/16
 * des:
 */
public class ProeduPage extends BaseFragment {
    @Override
    protected void initWidget() {
        GradientDrawable drawable1 = new GradientDrawable();
        float px = getContext().getResources().getDimension(R.dimen.dimen_10_px);
        drawable1.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
        drawable1.setColor(Color.parseColor("#FF0086CD"));
        LinearLayout layout1 = mRootView.findViewById(R.id.proedu_layout1);
        layout1.setBackground(drawable1);
        GradientDrawable drawable2 = new GradientDrawable();
        drawable2.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
        drawable2.setColor(Color.parseColor("#FFE67E22"));
        LinearLayout layout2 = mRootView.findViewById(R.id.proedu_layout2);
        layout2.setBackground(drawable2);
        GradientDrawable drawable3 = new GradientDrawable();
        drawable3.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
        drawable3.setColor(Color.parseColor("#FF27AE61"));
        LinearLayout layout3 = mRootView.findViewById(R.id.proedu_layout3);
        layout3.setBackground(drawable3);

        mRootView.findViewById(R.id.proedu_close).setOnClickListener(v -> UIService.getInstance().returnHome());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_proedu_page;
    }
}
