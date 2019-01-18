package com.cheerslife.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.support.annotation.ColorInt;
import android.support.v7.widget.AppCompatTextView;
import android.text.Html;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import com.cheerslife.RootPlat;
import com.cheerslife.ui.R;


@SuppressLint("AppCompatCustomView")
public class FontIconView extends TextView {

    private String icon;
    private int iconColor;

    public FontIconView(Context context) {
        this(context, null);
    }

    public FontIconView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FontIconView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private static final String TAG = "FontIconView";
    private void init(AttributeSet attrs) {
        initFont();
        initStyle(attrs);
        setGravity(Gravity.CENTER);
//        getViewTreeObserver().addOnGlobalLayoutListener(() -> setTextSize(Math.min(getWidth(), getHeight())));
        getViewTreeObserver().addOnPreDrawListener(onPreDrawListener);

    }
    private ViewTreeObserver.OnPreDrawListener onPreDrawListener=new ViewTreeObserver.OnPreDrawListener() {
        @Override
        public boolean onPreDraw() {
            getViewTreeObserver().removeOnPreDrawListener(this);
            setTextSize(Math.min(getWidth(), getHeight()) / 2   );
            return true;
        }
    };

    private void initStyle(AttributeSet attrs) {
        TypedArray array = getContext().obtainStyledAttributes(attrs, R.styleable.FontIconView);
        int num = array.getIndexCount();
        for (int i = 0; i < num; i++) {
            int attr = array.getIndex(i);
            if (attr == R.styleable.FontIconView_iconRes) {
                icon = array.getString(attr);
                setText(icon);
            } else if (attr == R.styleable.FontIconView_iconColor) {
                iconColor = array.getColor(attr, getResources().getColor(R.color.libui_Black));
                setTextColor(iconColor);
            }
        }
        array.recycle();
    }

    public void setIcon(String icon) {
        if (TextUtils.isEmpty(icon)) {
            Log.w(TAG, "setIcon: icon is null");
            return;
        }
        setText(Html.fromHtml(icon));
    }

    public void setIconColor(String color) {
        int colorInt = Color.parseColor(color);
        setIconColor(colorInt);
    }

    public void setIconColor(@ColorInt int color) {
        iconColor = color;
        setTextColor(color);
    }

    private void initFont() {
        setTypeface(RootPlat.iconTypeFace);
    }

}
