package com.cheerslife.lib_common;

import android.app.AlarmManager;
import android.content.Context;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Sets;

import java.util.Calendar;
import java.util.Set;

import io.realm.Realm;

/**
 * Author:rent
 * date:2019/1/28
 * des:
 */
public class Manage {

    private static final String SYNC_TIME_TAG = "SYNC_TIME_TAG";

    /**
     * 同步本地服务时间
     */
    public static void doSetLocalTime(Context mContext, long time) {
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

    static short Old_Minute = -1;

    public static void doTimeEvent(Event.DateTimeEvent event, long[] lastTimes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(TimeUtils.getNowTime());
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        if (Old_Minute == -1) {
            Old_Minute = (short) minute;
            lastTimes[0] = calendar.getTimeInMillis();
        }
        if (minute != Old_Minute && calendar.getTimeInMillis() - lastTimes[0] > 15 * 1000) {
            lastTimes[0] = calendar.getTimeInMillis();
            if (hour == 0 && minute == 0) {
                RestfulService.Init_Request_Url.clear();
            }
//           EventUtils.postEvent(new Event.MinuteTimeEvent(event.time));
            Old_Minute = (short) minute;
//            updateRemindData();
            removeTheDeleteData();
            HttpRestCloudService.ModelHttp.refresh();
        }
    }

    public static Set<Class> Task_Class = Sets.newHashSet();

    private static void removeTheDeleteData() {
        //rremoveTheDeleteData P_TASK.CLAS pLAT.GETrEALM WHEREH
        Plat.getRealm().executeTransaction(new Realm.Transaction() {
            @Override
            public void execute(Realm realm) {
                for (Class clazz : Task_Class) {
                    realm.where(clazz)
                            .notEqualTo("OFFWARD", Plat.OFFICEID + Plat.WARDID)
                            .findAll().deleteAllFromRealm();
                }
            }
        });
    }





}
