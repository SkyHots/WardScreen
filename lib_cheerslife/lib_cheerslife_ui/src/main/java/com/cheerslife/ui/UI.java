package com.cheerslife.ui;

import android.app.Application;
import android.content.Context;

import com.cheerslife.utils.api.DisplayUtils;

/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class UI {
    public static final String TAG = "platui";
    public static Application app;

    public static int dtp(int res_ico) {
        return DisplayUtils.dip2px(app, app.getResources().getDimension(res_ico));
    }

    public static int dtp(Application cx, int res_ico) {
        app = cx;
        return DisplayUtils.dip2px(app, app.getResources().getDimension(res_ico));
    }
}
