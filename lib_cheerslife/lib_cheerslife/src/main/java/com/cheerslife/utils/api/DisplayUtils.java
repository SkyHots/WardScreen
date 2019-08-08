package com.cheerslife.utils.api;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.lang.reflect.Field;

public class DisplayUtils {

    public static boolean isSoftShowing(Window window) {
        //获取当前屏幕内容的高度
        int screenHeight = window.getDecorView().getHeight();
        //获取View可见区域的bottom
        Rect rect = new Rect();
        //DecorView即为activity的顶级view
        window.getDecorView().getWindowVisibleDisplayFrame(rect);
        //考虑到虚拟导航栏的情况（虚拟导航栏情况下：screenHeight = rect.bottom + 虚拟导航栏高度）
        //选取screenHeight*2/3进行判断
        return screenHeight*2/3 > rect.bottom;
    }

    /**
     * 隐藏底部虚拟导航栏
     *
     * @return
     */
    public static void hideBottomNav(Window window) {
        if (Build.VERSION.SDK_INT > 11 && Build.VERSION.SDK_INT < 19) { // lower api
            View v = window.getDecorView();
            v.setSystemUiVisibility(View.GONE);
        } else if (Build.VERSION.SDK_INT >= 19) {
            //for new api versions.
            View decorView = window.getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN;
            decorView.setSystemUiVisibility(uiOptions);
        }
    }


    /**
     * 设置Activity的statusBar隐藏
     *
     * @param activity
     */
    public static void statusBarHide(Activity activity) {
        // 代表 5.0 及以上
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            View decorView = activity.getWindow().getDecorView();
            int option = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            decorView.setSystemUiVisibility(option);
            activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
            ActionBar actionBar = activity.getActionBar();
            actionBar.hide();
            return;
        }

        // versionCode > 4.4  and versionCode < 5.0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
    }


    /**
     * 导航栏，状态栏隐藏
     *
     * @param activity
     */
    public static void NavigationBarStatusBar(Activity activity, boolean hasFocus) {
        if (hasFocus && Build.VERSION.SDK_INT >= 19) {
            View decorView = activity.getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    /**
     * 导航栏，状态栏透明
     *
     * @param activity
     */
    public static void setNavigationBarStatusBarTranslucent(Activity activity) {
        if (Build.VERSION.SDK_INT >= 21) {
            View decorView = activity.getWindow().getDecorView();
            int option = View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            decorView.setSystemUiVisibility(option);
            activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
            activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
        ActionBar actionBar = activity.getActionBar();
        actionBar.hide();
    }


    /**
     * 获取屏幕高度（不包含通知栏与状态栏）
     *
     * @return
     */
    public static int getHeight_Without_ActionBar_and_NoticationBar(Context cx) {
        int screenHeight = getScreenHeightPixels(cx);
        int acitonbarHeight = (int) getActionBarHeight(cx);
        int noticationbarHeight = (int) getNoticationBarHeight(cx);
        return screenHeight - acitonbarHeight - noticationbarHeight;
    }

    public static int getScreenWidthPixels(Context cx) {
        return cx.getResources().getDisplayMetrics().widthPixels;
    }

    public static int getScreenHeightPixels(Context cx) {
        return cx.getResources().getDisplayMetrics().heightPixels;
    }

    public static float getActionBarHeight(Context cx) {

        TypedArray ta = cx
                .obtainStyledAttributes(new int[]{android.R.attr.actionBarSize});

        float h = ta.getDimension(0, 0);
        ta.recycle();

        return h;
    }

    public static float getNoticationBarHeight(Context cx) {
        Class<?> c = null;
        Object obj = null;
        Field field = null;

        int x = 0, statusBarHeight = 0;

        try {
            c = Class.forName("com.android.internal.R$dimen");
            obj = c.newInstance();
            field = c.getField("status_bar_height");
            x = Integer.parseInt(field.get(obj).toString());
            statusBarHeight = cx.getResources().getDimensionPixelSize(x);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return statusBarHeight;
    }

    public static int dip2px(Context cx, View view, float dpValue) {
        if (view.isInEditMode()) {
            return (int) dpValue;
        } else {
            return dip2px(cx, dpValue);
        }
    }

    public static int sp2px(Context cx, View view, float spValue) {
        if (view.isInEditMode()) {
            return (int) spValue;
        } else {
            return sp2px(cx, spValue);
        }
    }

    public static int dip2px(Context cx, float dpValue) {

        final float scale = cx.getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    public static int px2dip(Context cx, float pxValue) {
        final float scale = cx.getResources().getDisplayMetrics().density;
        return (int) (pxValue / scale + 0.5f);
    }

    public static int sp2px(Context cx, float spValue) {
        final float scale = cx.getResources().getDisplayMetrics().scaledDensity;
        return (int) (spValue * scale + 0.5f);
    }

    public static int px2sp(Context cx, float pxValue) {
        final float scale = cx.getResources().getDisplayMetrics().scaledDensity;
        return (int) (pxValue / scale + 0.5f);
    }

    public static float pt2px(float ptValue) {
        return ptValue * 1.3F;
    }

    public static float px2pt(float pxValue) {
        return pxValue / 1.3F;
    }

    public static float pt2sp(float ptValue) {
        return ptValue * 2.22F;
    }

    public static float sp2pt(float spValue) {
        return spValue / 2.22F;
    }

}
