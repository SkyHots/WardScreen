package com.cheerslife.pro_door.view;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.widget.NestedScrollView;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;

import com.cheerslife.lib_common.Event;
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.third.EventUtils;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2020/06/08
 *     desc   :
 * </pre>
 */
public class MyScrollView extends NestedScrollView {

    private static final String TAG = "MyScrollView";

    private int a = 0;

    public void set() {
        setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {

                if (scrollY > oldScrollY) {
                    Log.e(TAG, "Scroll DOWN");
                    a = 0;
                }
                if (scrollY < oldScrollY) {
                    Log.e(TAG, "Scroll UP");
                    a = 0;
                }

                if (scrollY == 0) {
                    Log.e(TAG, "TOP SCROLL");
                    a = 0;
                }

                if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
                    Log.e(TAG, "BOTTOM SCROLL");
                    a = 1;
                }
            }
        });
    }


    public MyScrollView(@NonNull Context context) {
        super(context);
        set();
    }

    public MyScrollView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        set();
    }

    public MyScrollView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        set();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return super.onInterceptTouchEvent(ev);
    }

    private float x1, y1, x2, y2;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            //当手指按下的时候
            x1 = event.getX();
            y1 = event.getY();
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            //当手指离开的时候
            x2 = event.getX();
            y2 = event.getY();

            if (a == 1 && y1 - y2 > 100) {
                EventUtils.postEvent(new Event.GreenLampEvent(true));
                UIService.getInstance().postPage(DoorPageKey.DoorComing);
                return true;
            } else {
                return super.onTouchEvent(event);
            }
        }
        return super.onTouchEvent(event);
    }
}
