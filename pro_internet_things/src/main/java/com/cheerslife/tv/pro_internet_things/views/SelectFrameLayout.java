package com.cheerslife.tv.pro_internet_things.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

public class SelectFrameLayout extends FrameLayout {
    public SelectFrameLayout(Context context) {
        super(context);
    }

    public SelectFrameLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SelectFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            child.setSelected(selected);
        }
    }
}
