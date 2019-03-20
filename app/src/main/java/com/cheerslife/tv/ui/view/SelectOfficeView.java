package com.cheerslife.tv.ui.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.List;

import am.widget.wraplayout.WrapLayout;

/**
 * Author:rent
 * date:2019/3/19
 * des:
 */
public class SelectOfficeView extends PopupWindow {
    static int dtp(float dpValue) {
        return DisplayUtils.dip2px(Plat.app, dpValue);
    }

    private static View initView(List<P_Hospital> pHospitals,View.OnClickListener listener, Context mCtx) {
        WrapLayout wrapLayout = (WrapLayout) LayoutInflater.from(mCtx).inflate(
                R.layout.selectview, null);

        wrapLayout.removeAllViews();
        GradientDrawable gradientDrawable = new GradientDrawable();
        float px = dtp(3);
        gradientDrawable.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
        gradientDrawable.setColor(Color.parseColor("#92AFC1"));
        for (P_Hospital hospital : pHospitals) {
            TextView textView = new TextView(mCtx);
            textView.setTextColor(mCtx.getResources().getColor(R.color.libui_White));
            textView.setBackground(gradientDrawable);
            textView.setText(hospital.getOfficeName());
            textView.setTag(hospital.getOfficeID());
            textView.setTextSize(mCtx.getResources().getDimension(R.dimen.dimen_18_px));
            textView.setBackground(mCtx.getResources().getDrawable(R.drawable.selector_office_select));
            textView.setPadding(dtp(5), dtp(3), dtp(5), dtp(3));
            wrapLayout.addView(textView);
           textView.setOnClickListener(listener);
        }
        return wrapLayout;
    }

    public SelectOfficeView(Context context, List<P_Hospital> pHospitals,View.OnClickListener listener) {
        super(initView(pHospitals, listener, context), DisplayUtils.getScreenWidthPixels(context),
               ViewGroup.LayoutParams.WRAP_CONTENT);
    }


}
