package com.cheerslife.tv.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.RelativeLayout;

/**
 * Author:rent
 * date:2019/3/5
 * des:
 */
public class BotomNavRelative extends RelativeLayout {
    public BotomNavRelative(Context context) {
        super(context);
    }

    public BotomNavRelative(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public BotomNavRelative(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public BotomNavRelative(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN)
            return true;
        return super.onTouchEvent(event);
    }
}
