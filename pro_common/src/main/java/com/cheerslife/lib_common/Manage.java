package com.cheerslife.lib_common;

import android.app.AlarmManager;
import android.content.Context;
import android.icu.util.TimeZone;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;

import java.util.Calendar;
import java.util.Date;

import io.realm.RealmResults;

/**
 * Author:rent
 * date:2019/1/28
 * des:
 */
public class Manage {

    private static final String SYNC_TIME_TAG = "SYNC_TIME_TAG";

    /**同步本地服务时间
     * */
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
        if (Old_Minute == -1)
            Old_Minute = (short) minute;
        if (minute != Old_Minute) {
            if (hour == 0 && minute == 0) {
                RestfulService.Init_Request_Url.clear();
            }
            EventUtils.postEvent(new Event.MinuteTimeEvent(event.time));
            Old_Minute = (short) minute;
            if (!Plat.IsScreenSave) {
                int second = calendar.get(Calendar.SECOND);
                if ((hour == 0 && minute == 0 && second <= 5)
                        || (hour == 12 && minute == 0 && second <= 5)) {
                    EventUtils.postEvent(new Event.ScreenLockEvent((short) 1));
                    return;
                }
            }
            if (!Plat.IsLockScreen) {
                long time = TimeUtils.getNowTime();
                if (lastTimes[0] != 0 && time - lastTimes[0] > Plat.BuildConfig.SCREEN_LOCK) {
                    EventUtils.postEvent(new Event.ScreenLockEvent((short) 0));
                    lastTimes[0] = time;
                    return;
                }
            }

//            new Thread(HttpRestCloudService.ModelHttp::refresh).start();
            updateRemindData();
            if (!Plat.IsLockScreen && !Plat.IsScreenSave
                    && Plat.IsAfterTouchDown) {
                Plat.getRealm().executeTransactionAsync(realm -> {
                    for (Class clazz : HttpRestCloudService.allRealmPojos) {
                        RealmResults realmResults = realm.where(clazz).equalTo("isNew", false).findAll();
                        if (realmResults != null && realmResults.size() > 0) {
                            realmResults.deleteAllFromRealm();
                        }
                    }
                }, () -> {
                    if (LogLevel.LOG3)
                        LogFile.saveLog("刷新前删除所有数据源成功 ", false);
                }, error -> {
                    LogFile.saveLog("刷新前删除所有数据源失败 " + (error != null ? error.getMessage() : ""), true);
                });
                HttpRestCloudService.ModelHttp.refresh();
//            new Thread(HttpRestCloudService.ModelHttp::refresh).start();
            }
        }
    }

    private static void updateRemindData() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date(TimeUtils.getNowTime()));
        calendar.add(Calendar.MINUTE, -1);
        RealmResults<P_RemindData> remindDatas = Plat.getRealm().where(P_RemindData.class).lessThanOrEqualTo("TimeRecord", new Date(TimeUtils.getNowTime()))
                .greaterThan("TimeRecord", calendar.getTime())
                .equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew", true).findAll();
        if (remindDatas != null && remindDatas.size() > 0) {
            for (P_RemindData remindData : remindDatas) {
                try {
                    P_NurseMessagePojo.Insert insert = new P_NurseMessagePojo.Insert();
                    P_Patient patient = Plat.getRealm().where(P_Patient.class)
                            .equalTo("InHosID", remindData.getInHosID())
                            .equalTo("InHosTimes", remindData.getInHosTimes())
                            .equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    P_NurseItem item = Plat.getRealm().where(P_NurseItem.class).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("ItemID", remindData.getItemID()).equalTo("isNew", true)
                            .findFirst();
                    if (item == null)
                        continue;
                    insert.bedNo(patient.getBedNO());
                    boolean isImportant = item.isImportantShow();
                    String itemType = item.getItemType();
                    String iteName = item.getItemName();
                    if ("体温提示".equals(itemType)) {
                        P_NurseTempItem tempItem = Plat.getRealm().where(P_NurseTempItem.class).equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("ItemID", remindData.getItemID()).equalTo("isNew", true).findFirst();
                        String str = "";
                        if (tempItem == null)
                            continue;
                        str = tempItem.getFrequencyName();
                        insert.title(patient.getBedNO() + " " + patient.getPatientName() + " " + iteName + "  (" + str + ")");
                    } else {
                        P_NurseItemSub itemSub = Plat.getRealm().where(P_NurseItemSub.class).equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("ItemID", remindData.getItemID())
                                .equalTo("PeriodID", remindData.getPeriodID())
                                .equalTo("OfficeID", Plat.OFFICEID)
                                .equalTo("isNew", true)
                                .findFirst();
                        if (itemSub == null)
                            continue;
                        if (!isImportant) {
                            String bend = patient.getBedNO();
                            if (patient.getBedNO().lastIndexOf("床") == -1)
                                bend = patient.getBedNO() + "床";
                            insert.title(bend + " " + patient.getPatientName() + " " + itemSub.getPeriodName());
                        } else {
                            String bend = patient.getBedNO();
                            if (patient.getBedNO().lastIndexOf("床") == -1)
                                bend = patient.getBedNO() + "床";
                            insert.title(bend + " " + patient.getPatientName() + " " + iteName + "  (" + itemSub.getPeriodName() + ")");
                        }
                    }
                    insert.type(P_NurseMessagePojo.ALARM);
                    insert.insert();
                } catch (Exception e) {
                    ToastUtils.showShort(new String("错误日志收集1019"));
                }
            }
        }
    }
}
