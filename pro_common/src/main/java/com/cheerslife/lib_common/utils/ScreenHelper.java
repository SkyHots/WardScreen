package com.cheerslife.lib_common.utils;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Log;

import com.cheerslife.BuildConfig;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.SystemConfig;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.api.TimeUtils;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ScreenHelper {

    public static final String TAG = "ScreenHelper";

    /**
     * 2. SCREEN_BRIGHTNESS_MODE_AUTOMATIC=1 为自动调节屏幕亮度
     * 3. SCREEN_BRIGHTNESS_MODE_MANUAL=0  为手动调节屏幕亮度
     */
    public static int getScreenMode(Context c) {
        int screenMode = 0;
        try {
            screenMode = Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE);
        } catch (Exception localException) {
            Log.e(TAG, "getScreenMode: fail" + localException.getMessage());
        }
        return screenMode;
    }

    /**
     * 获得当前屏幕亮度值  0--255
     */
    public static int getScreenBrightness(Context c) {
        int screenBrightness = 255;
        try {
            screenBrightness = Settings.System.getInt(c.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Exception localException) {
            Log.e(TAG, "getScreenBrightness: fail" + localException.getMessage());
        }
        return screenBrightness;
    }

    /**
     * 设置当前屏幕亮度的模式
     * SCREEN_BRIGHTNESS_MODE_AUTOMATIC=1 为自动调节屏幕亮度
     * SCREEN_BRIGHTNESS_MODE_MANUAL=0  为手动调节屏幕亮度
     */
    public static void setScreenMode(Context c, int paramInt) {
        try {
            Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE, paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
            Log.e(TAG, "setScreenMode: fail" + localException.getMessage());
        }
    }

    /**
     * 设置当前屏幕亮度值  0--255
     */
    public static void saveScreenBrightness(Context c, int paramInt) {
        try {
            Settings.System.putInt(c.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, paramInt);
        } catch (Exception localException) {
            localException.printStackTrace();
            Log.e(TAG, "saveScreenBrightness: " + localException.getMessage());
        }
    }

    /**
     * 保存当前的屏幕亮度值，并使之生效
     */
    /*public static void setScreenBrightness(Activity c, int paramInt) {
        Window localWindow = c.getWindow();
        WindowManager.LayoutParams localLayoutParams = localWindow.getAttributes();
        float f = paramInt / 255.0F;
        localLayoutParams.screenBrightness = f;
        localWindow.setAttributes(localLayoutParams);
        Log.e(TAG, "setScreenBrightness: layoutparam");
    }*/

    public static void reboot(Context context) {
        long minutes = SystemClock.elapsedRealtime() / 1000 / 60;
        List<SystemConfig> list = MMKVUtils.readSystemConfigList();
        boolean isTest = isTest(list);
        /*if (BuildConfig.DEBUG)
            Log.e(TAG,
                    "CurrentTime=" + TimeUtils.getNowFormatTime(TimeUtils.SDF_DEFAULT) + ",TurnOnTime=" + minutes + ",IsTest=" + isTest);*/
        if (isTest && !Plat.PlatConfig.DOOR) {
            String dayOfMonths = "";
            for (SystemConfig config : list) {
                if ("床头屏每月重启日期".equals(config.ConfigName)) {
                    dayOfMonths = config.ConfigValue;
                    break;
                }
            }
            if (!TextUtils.isEmpty(dayOfMonths)) {
                String[] split = dayOfMonths.split(",");
                List<String> dayOfMonthsList = Arrays.asList(split);
                Calendar calendar = Calendar.getInstance();
                String day = calendar.get(Calendar.DAY_OF_MONTH) + "";
                if (dayOfMonthsList.contains(day)) {
                    String time = "";
                    for (SystemConfig config : list) {
                        if ("床头屏重启时间".equals(config.ConfigName)) {
                            time = config.ConfigValue;
                            break;
                        }
                    }
                    String current = TimeUtils.SDF_HOUR_MINITES.format(new Date());
                    String begin = time.substring(0, 5);
                    String end = time.substring(6);
                    boolean flag = belongCalendar(current, begin, end);
                    if (flag) {
                        if (BuildConfig.DEBUG)
                            Log.e(TAG, "LastRebootTime: " + MMKVUtils.readLastRebootTime());
                        if (!time.equals(MMKVUtils.readLastRebootTime())) {
                            reboot(context, time);
                        } else {
                            if (minutes > 24 * 60) {
                                reboot(context, time);
                            }
                        }
                    }
                }
            }
        }
    }

    @Nullable
    private static boolean isTest(List<SystemConfig> list) {
        boolean isTest = false;
        boolean isDoor = Plat.PlatConfig.DOOR;
        for (SystemConfig config : list) {
            String value = config.ConfigValue;
            if (isDoor) {
                if ("门口屏休眠时间".equals(config.ConfigName)) {
                    isTest = false;
                    break;
                }
            } else {
                if ("床头屏休眠时间".equals(config.ConfigName)) {
                    isTest = false;
                }
                if (config.ConfigName.equals("临时测试休眠对象")) {
                    if (!TextUtils.isEmpty(value)) {
                        String[] split = value.split(";");
                        String officeID = split[0];
                        List<String> bedList = (List<String>) Arrays.asList(split[1].split(","));
                        if (Plat.OFFICEID.equals(officeID)) {
                            if (bedList.contains(Plat.BEDNO)) {
                                isTest = true;
                            }
                        }
                    }
                }
            }
        }
        return isTest;
    }


    public static boolean belongCalendar(String nowTime, String beginTime, String endTime) {
        int set = Integer.parseInt(nowTime.replaceAll(":", ""));
        int begin = Integer.parseInt(beginTime.replaceAll(":", ""));
        int end = Integer.parseInt(endTime.replaceAll(":", ""));
        if (begin > end) {
            return set < end || set > begin;
        } else {
            return set > begin && set < end;
        }
    }

    public static void reboot(Context c, String time) {
        try {
            MMKVUtils.writeLastRebootTime(time);
            Intent intent2 = new Intent(Intent.ACTION_REBOOT);
            intent2.putExtra("nowait", 1);
            intent2.putExtra("interval", 1);
            intent2.putExtra("window", 0);
            c.sendBroadcast(intent2);
            saveLog("reboot!!!");
        } catch (Exception e) {
            saveLog("reboot fail !!!");
        }
    }

    private static void saveLog(String content) {
        String path = Plat.PlatConfig.LOGFILE_PATH_REBOOT + TimeUtils.dateFormat(Plat.INIT_TIME, TimeUtils.SDF_DATE_3) + ".txt";
        String date = TimeUtils.getNowTimeToString(TimeUtils.SDF_DEFAULT);
        String TAG = "\r\n" + date + "----->" + content + "\r\n";
        FileUtils.writeFile(path, TAG, true);
    }

}
