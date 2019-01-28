package com.cheerslife.lib_common;

import android.app.AlarmManager;
import android.content.Context;
import android.icu.util.TimeZone;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;

/**
 * Author:rent
 * date:2019/1/28
 * des:
 */
public class Manage {

    private static final String SYNC_TIME_TAG = "SYNC_TIME_TAG";

    public static void doTime(Context mContext, long time) {
        boolean is24Hour = DateFormat.is24HourFormat(mContext);
        if (LogLevel.LOG1)
            Log.i(SYNC_TIME_TAG, "is24Hour " + is24Hour);
        if (!is24Hour) {
            android.provider.Settings.System.putString(mContext.getContentResolver(),
                    android.provider.Settings.System.TIME_12_24, "24");
            if (LogLevel.LOG1)
                Log.i(SYNC_TIME_TAG, "设置 24 hour ");
        }
        try {
            boolean isAUTO_TIME_ZONE = android.provider.Settings.Global.getInt(mContext.getContentResolver(),
                    android.provider.Settings.Global.AUTO_TIME_ZONE) > 0;
            if (LogLevel.LOG1)
                Log.i(SYNC_TIME_TAG, "isAUTO_TIME_ZONE " + isAUTO_TIME_ZONE);
            if (isAUTO_TIME_ZONE) {
                android.provider.Settings.Global.putInt(mContext.getContentResolver(),
                        android.provider.Settings.Global.AUTO_TIME_ZONE, 0);
                if (LogLevel.LOG1)
                    Log.i(SYNC_TIME_TAG, "设置 TimeZone");
            }
        } catch (Settings.SettingNotFoundException e) {
        }

        try {
            boolean AUTO_TIME = android.provider.Settings.Global.getInt(mContext.getContentResolver(),
                    android.provider.Settings.Global.AUTO_TIME) > 0;
            if (LogLevel.LOG1)
                Log.i(SYNC_TIME_TAG, "AUTO_TIME " + AUTO_TIME);
            if (AUTO_TIME) {
                android.provider.Settings.Global.putInt(mContext.getContentResolver(),
                        android.provider.Settings.Global.AUTO_TIME, 0);
                if (LogLevel.LOG1)
                    Log.i(SYNC_TIME_TAG, "设置 AUTO_TIME ");
            }
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }

        if (time / 1000 < Integer.MAX_VALUE) {
            if (LogLevel.LOG1)
                Log.i(SYNC_TIME_TAG, "time is " + time);
            ((AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE)).setTimeZone("GMT+08:00");
            ((AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE)).setTime(time);
//            SystemClock.setCurrentTimeMillis(time);
            if (LogLevel.LOG1)
                Log.i(SYNC_TIME_TAG, "time is sync ");
            Plat.SYNC_TIME = true;
        }
    }
}
