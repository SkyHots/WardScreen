package com.cheerslife.pro_door.view;

import android.util.Log;
import android.view.GestureDetector;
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
public class GestureImpl implements GestureDetector.OnGestureListener {

    private static final String TAG = "GestureImpl";
    private static final int FLIP_DISTANCE = 100;

    @Override
    public boolean onSingleTapUp(MotionEvent e) {
        return false;
    }

    @Override
    public void onShowPress(MotionEvent e) {
    }

    @Override
    public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
        return false;
    }

    @Override
    public void onLongPress(MotionEvent e) {
    }

    /**
     * e1 The first down motion event that started the fling. e2 The
     * move motion event that triggered the current onFling.
     */
    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        if (e1.getX() - e2.getX() > FLIP_DISTANCE) {
            Log.e(TAG, "向左滑...");

            return true;
        }
        if (e2.getX() - e1.getX() > FLIP_DISTANCE) {
            Log.e(TAG, "向右滑...");
            return true;
        }
        if (e1.getY() - e2.getY() > FLIP_DISTANCE) {
            Log.e(TAG, "向上滑...");
            EventUtils.postEvent(new Event.GreenLampEvent(true));
            UIService.getInstance().postPage(DoorPageKey.DoorComing);
            return true;
        }
        if (e2.getY() - e1.getY() > FLIP_DISTANCE) {
            Log.e(TAG, "向下滑...");
            return true;
        }
        Log.d("TAG", e2.getX() + " " + e2.getY());
        return false;
    }

    @Override
    public boolean onDown(MotionEvent e) {
        return true;
    }
}
