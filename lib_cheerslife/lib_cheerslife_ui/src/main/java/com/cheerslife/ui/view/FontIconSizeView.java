package com.cheerslife.ui.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;

@SuppressLint("AppCompatCustomView")
public class FontIconSizeView extends FontIconView {


    public FontIconSizeView(Context context) {
        this(context, null);
    }

    public FontIconSizeView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FontIconSizeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        initFont();
        initStyle(attrs);
        setGravity(Gravity.CENTER);

    }


}