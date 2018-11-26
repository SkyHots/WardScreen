package com.cheerslife.lib_common.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Outline;
import android.support.annotation.Nullable;
import android.support.design.widget.TabLayout;
import android.support.v4.view.ViewPager;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.R;
import com.cheerslife.utils.api.DisplayUtils;

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class MenuTabLayout extends MenuCustomLinear {
    public MenuTabLayout(Context context) {
        super(context);
    }

    public MenuTabLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public MenuTabLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public MenuTabLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public TabLayout tablayout;
    public ViewPager viewPager;

    @Override
    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        LayoutInflater layoutInflater = LayoutInflater.from(mCtx);
        tablayout = (TabLayout) layoutInflater.inflate(R.layout.libcom_menu_title_tablayout, null);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, DisplayUtils.dip2px(mCtx, 29));
        this.addView(tablayout, layoutParams);

        LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        layoutParams1.setMargins(0, 0, 0, DisplayUtils.dip2px(getContext(), 2));
        viewPager = (ViewPager) layoutInflater.inflate(R.layout.libcom_menu_content_viewpager, null);
        this.addView(viewPager, layoutParams1);


        int px = DisplayUtils.dip2px(getContext(), 4);
        viewPager.setElevation(px);
        viewPager.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(px, 0, view.getWidth() - px, view.getHeight() - 12, 5);
            }
        });
    }
}
