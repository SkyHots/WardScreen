package com.cheerslife.lib_common.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Outline;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.R;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/6
 * des: 参考 护理模块 值班医生 换床 便签
 */
public class MenuCustomLinear extends LinearLayout {
    Context mCtx;

    public MenuCustomLinear(Context context) {
        super(context);
        mCtx = context;
    }

    public MenuCustomLinear(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        mCtx = context;
        init(attrs, 0, 0);
    }

    public MenuCustomLinear(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mCtx = context;
        init(attrs, defStyleAttr, 0);
    }

    public MenuCustomLinear(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        mCtx = context;
        init(attrs, defStyleAttr, defStyleRes);
    }

    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        LayoutInflater layoutInflater = LayoutInflater.from(mCtx);
        LinearLayout title = (LinearLayout) layoutInflater.inflate(R.layout.libcom_menu_title, null);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, DisplayUtils.dip2px(mCtx, 29));
        this.addView(title, layoutParams);

        LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                0);
        layoutParams1.weight = 1;
        layoutParams1.setMargins(0, 0, 0, DisplayUtils.dip2px(getContext(), 2));
        FrameLayout frameLayout = (FrameLayout) layoutInflater.inflate(R.layout.libcom_menu_content, null);
        this.addView(frameLayout, layoutParams1);
        mListView = frameLayout.findViewById(R.id.menu_content_listview);
        TypedArray typedArray = mCtx.getTheme().obtainStyledAttributes(attrs, R.styleable.LibComMenuAttr, defStyleAttr, defStyleRes);
        int titleBG = typedArray.getResourceId(R.styleable.LibComMenuAttr_libcom_titlebgcolor, R.drawable.libcom_shape_meue_title);
        title.setBackgroundResource(titleBG);
        String text = typedArray.getString(R.styleable.LibComMenuAttr_libcom_text);
        ((TextView) title.findViewById(R.id.menu_title_text)).setText(text);

        float fontsize = typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_textsize, (float) DisplayUtils.sp2px(getContext(), 12));
        ((TextView) title.findViewById(R.id.menu_title_text)).setTextSize(DisplayUtils.px2sp(getContext(), fontsize));
        float texttopmargin = typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_textmargintop, (float) DisplayUtils.dip2px(getContext(), 6));
        LinearLayout.LayoutParams params = ((LinearLayout.LayoutParams) (title.findViewById(R.id.menu_title_text)).getLayoutParams());
        params.setMargins(params.leftMargin, (int) texttopmargin, params.rightMargin, params.bottomMargin);
        title.findViewById(R.id.menu_title_text).setLayoutParams(params);

        int px = DisplayUtils.dip2px(getContext(), 4);
        frameLayout.setElevation(px);
        frameLayout.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(px, 0, view.getWidth() - px, view.getHeight() - 10, 5);
            }
        });
        typedArray.recycle();

    }

    public ListView mListView;

}
