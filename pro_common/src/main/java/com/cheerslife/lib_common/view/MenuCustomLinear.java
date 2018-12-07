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

    protected ViewGroup content;
    protected LinearLayout title;

    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        TypedArray typedArray = mCtx.getTheme().obtainStyledAttributes(attrs, R.styleable.LibComMenuAttr, defStyleAttr, defStyleRes);
        LayoutInflater layoutInflater = LayoutInflater.from(mCtx);
        title = (LinearLayout) layoutInflater.inflate(R.layout.libcom_menu_title, null);
        float height = typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_titleheight, (float) DisplayUtils.sp2px(getContext(), 29));
        LinearLayout.LayoutParams titleParam = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) height);
        this.addView(title, titleParam);

        LinearLayout.LayoutParams contenParam = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                0);
        int margin = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_margin, (float) DisplayUtils.sp2px(getContext(), 0));
        int marginStart = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_marginStart, (float) DisplayUtils.sp2px(getContext(), 0));
        int marginEnd = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_marginEnd, (float) DisplayUtils.sp2px(getContext(), 0));
        int marginTop = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_marginTop, (float) DisplayUtils.sp2px(getContext(), 0));
        int marginBotm = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_marginBotm, (float) DisplayUtils.sp2px(getContext(), 6));
        contenParam.setMargins(marginStart == 0 ? margin : marginStart, marginTop == 0 ? margin : marginTop
                , marginEnd == 0 ? margin : marginEnd
                , marginBotm == 0 ? margin : marginBotm);

        contenParam.weight = 1;
        contenParam.setMargins(0, 0, 0, DisplayUtils.dip2px(getContext(), 2));
        content = (ViewGroup) getContentView();
        int pad = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_pad, (float) DisplayUtils.sp2px(getContext(), 0));
        int padStart = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_padStart, (float) DisplayUtils.sp2px(getContext(), 9));
        int padEnd = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_padEnd, (float) DisplayUtils.sp2px(getContext(), 9));
        int padTop = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_padTop, (float) DisplayUtils.sp2px(getContext(), 0));
        int padBotm = (int) typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_content_padBotm, (float) DisplayUtils.sp2px(getContext(), 0));
        content.setPadding(padStart == 0 ? pad : padStart, padTop == 0 ? pad : padTop
                , padEnd == 0 ? pad : padEnd
                , padBotm == 0 ? pad : padBotm);
        this.addView(content, contenParam);
        int color = typedArray.getColor(R.styleable.LibComMenuAttr_libcom_content_bg, 0);
        if (color != 0)
            content.setBackgroundColor(color);
        mListView = content.findViewById(R.id.menu_content_listview);
        int titleBG = typedArray.getResourceId(R.styleable.LibComMenuAttr_libcom_titlebgcolor, R.drawable.libcom_shape_meue_title);
        title.setBackgroundResource(titleBG);
        String text = typedArray.getString(R.styleable.LibComMenuAttr_libcom_text);
        int titletextcolor = typedArray.getColor(R.styleable.LibComMenuAttr_libcom_textcolor, 0);
        if (titletextcolor != 0)
            ((TextView) title.findViewById(R.id.menu_title_text)).setTextColor(titletextcolor);
        ((TextView) title.findViewById(R.id.menu_title_text)).setText(text);

        float fontsize = typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_textsize, (float) DisplayUtils.sp2px(getContext(), 12));
        ((TextView) title.findViewById(R.id.menu_title_text)).setTextSize(DisplayUtils.px2sp(getContext(), fontsize));
        float texttopmargin = typedArray.getDimension(R.styleable.LibComMenuAttr_libcom_textmargintop, (float) DisplayUtils.dip2px(getContext(), 6));
        LinearLayout.LayoutParams params = ((LinearLayout.LayoutParams) (title.findViewById(R.id.menu_title_text)).getLayoutParams());
        params.setMargins(params.leftMargin, (int) texttopmargin, params.rightMargin, params.bottomMargin);
        title.findViewById(R.id.menu_title_text).setLayoutParams(params);

        if (typedArray.getBoolean(R.styleable.LibComMenuAttr_libcom_botlevation, true)) {
            int px = DisplayUtils.dip2px(getContext(), 4);
            content.setElevation(px);
            content.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(px, 0, view.getWidth() - px, view.getHeight() - 10, 5);
                }
            });
        }
        typedArray.recycle();

    }

    public ListView mListView;

    protected View getContentView() {
        LayoutInflater layoutInflater = LayoutInflater.from(mCtx);
        return layoutInflater.inflate(R.layout.libcom_menu_content, null);
    }

}
