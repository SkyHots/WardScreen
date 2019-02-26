package com.cheerslife.utils;

import android.view.View;

import com.cheerslife.R;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Author:rent
 * date:2018/12/2
 * des:
 */
public class ButtonUtils {
    static private boolean ButtonLock;

    public static boolean isButtonLock() {
        return isButtonLock(1500);
    }

    static Timer timer = new Timer();

    public static boolean isButtonLock(int millisecond) {
        if (!ButtonLock) {
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    ButtonLock = false;
                }
            }, millisecond);
            ButtonLock = true;
            return false;
        }
        return ButtonLock;
    }

    public static boolean isButtonClickTimes(View view, short times, long time) {
        if (view == null || times <= 0 || time < 50)
            return false;
        Object object = view.getTag(R.id.lib_view_btn_times_tag);
        if (object == null) {
            view.postDelayed(() -> view.setTag(R.id.lib_view_btn_times_tag, null), time);
        }
        Integer integer = object != null ? (Integer) object : 0;
        if (integer >= times) {
            view.setTag(R.id.lib_view_btn_times_tag, null);
            return true;
        }
        view.setTag(R.id.lib_view_btn_times_tag, ++integer);
        return false;
    }
}
