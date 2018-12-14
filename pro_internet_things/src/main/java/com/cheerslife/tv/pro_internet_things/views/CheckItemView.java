package com.cheerslife.tv.pro_internet_things.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioGroup;

public class CheckItemView extends LinearLayout implements ICheckedView {
    private OnCheckedChangeListener mOnCheckedChangeListener;
    private boolean isChecked = false;
    public void setOnCheckedChangeListener(OnCheckedChangeListener onCheckedChangeListener) {
        this.mOnCheckedChangeListener = onCheckedChangeListener;
    }

    public CheckItemView(Context context) {
        super(context);
        init();
    }

    public CheckItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CheckItemView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
    }

    @Override
    public void setChecked(boolean checked) {
        isChecked = checked;
        if (mOnCheckedChangeListener != null) {
            mOnCheckedChangeListener.onCheckedChanged(this, checked);
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                child.setSelected(isChecked);
            }
        }
    }

    @Override
    public boolean performClick() {
        toggle();
        return super.performClick();
    }

    private void toggle() {
        if (!isChecked()) {
            setChecked(!isChecked());
        }
    }

    @Override
    public boolean isChecked() {
        return isChecked;
    }

    public interface OnCheckedChangeListener {
        void onCheckedChanged(CheckItemView itemView, boolean isChecked);
    }
}
