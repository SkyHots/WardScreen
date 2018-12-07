package com.cheerslife.ui.view;

import android.content.Context;
import android.support.v7.widget.AppCompatTextView;
import android.util.AttributeSet;

import com.cheerslife.RootPlat;

/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class IconTextView extends AppCompatTextView {
    public IconTextView(Context context) {
        super(context);
        init();
    }

    public IconTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public IconTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        this.setTypeface(RootPlat.iconTypeFace);
    }
}
