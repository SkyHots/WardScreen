package com.cheerslife.utils;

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
}
