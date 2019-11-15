package com.cheerslife.utils.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.common.base.Strings;

/**
 * Author:rent
 * date:2018/11/19
 * des:
 */
public class ToastUtils {

    static Context cx;

    public static void init(Context cx) {
        ToastUtils.cx = cx;
    }

    public static void showThrowable(Throwable t) {
        if (t != null)
            showShort(t.getMessage());
    }

    public static void showException(Exception e) {
        if (e != null)
            showShort(e.getMessage());
    }

    public static void showShort(int resId) {
        show(resId, Toast.LENGTH_SHORT);
    }

    public static void showShort(String msg) {
        show(msg, Toast.LENGTH_SHORT);
    }

    public static void showLong(int resId) {
        show(resId, Toast.LENGTH_LONG);
    }

    public static void showLong(String msg) {
        show(msg, Toast.LENGTH_LONG);
    }

    public static void show(int resId, int duration) {
        String msg = cx.getString(resId);
        show(msg, duration);
    }

    public static void show(final String msg, final int duration) {

        if (Strings.isNullOrEmpty(msg))
            return;

        Handler h = new Handler(Looper.getMainLooper());
        h.post(new Runnable() {

            @Override
            public void run() {
                showToast(cx, msg, duration);
            }
        });

        h = null;
    }

    /**
     * 之前显示的内容
     */
    private static String oldMsg;
    /**
     * Toast对象
     */
    private static Toast toast = null;
    /**
     * 第一次时间
     */
    private static long oneTime = 0;
    /**
     * 第二次时间
     */
    private static long twoTime = 0;

    /**
     * 显示Toast
     *
     * @param context
     * @param message
     */
    private static void showToast(Context context, String message, int duration) {
        if (toast == null) {
            toast = Toast.makeText(context, message, duration);
            toast.show();
            oneTime = System.currentTimeMillis();
        } else {
            twoTime = System.currentTimeMillis();
            if (message.equals(oldMsg)) {
                if (twoTime - oneTime > duration) {
                    toast.show();
                }
            } else {
                oldMsg = message;
                toast.setText(message);
                toast.show();
            }
        }
        oneTime = twoTime;
    }
}
