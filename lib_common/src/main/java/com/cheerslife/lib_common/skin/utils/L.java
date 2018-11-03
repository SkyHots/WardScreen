package com.cheerslife.lib_common.skin.utils;

import android.util.Log;

/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public class L
{
    private static final String TAG = "Skin";
    private static boolean debug = false;

    public static void e(String msg)
    {
        if (debug)
            Log.e(TAG, msg);
    }

}
