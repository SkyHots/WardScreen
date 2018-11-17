package com.cheerslife.utils.api;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public final class TimeUtils {
    public static final SimpleDateFormat SDF_DEFAULT = new SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE_2 = new SimpleDateFormat(
            "yyyy/MM/dd", Locale.getDefault());
    public static final SimpleDateFormat SDF_TIME = new SimpleDateFormat(
            "HH:mm:ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_HOUR_MINITES = new SimpleDateFormat(
            "HH:mm", Locale.getDefault());
    public static final SimpleDateFormat SDF_SECONDS = new SimpleDateFormat(
            "ss", Locale.getDefault());

    public static long getNowTime() {
        ///return Calendar.getInstance().getTimeInMillis();
        //return new Date().getTime();
        return System.currentTimeMillis();//速度最快
    }

    public static String getNowFormatTime(SimpleDateFormat format) {
        return format.format(getNowTime());
    }

    public static String getNowWeek() {
//        Date date = new Date();
//        SimpleDateFormat dateFm = new SimpleDateFormat("EEEE", Locale.getDefault());//EEEE代表星期，如“星期四”；MMMM代表中文月份，如“七月”；MM代表月份，如“07”；yyyy代表年份，
//        return dateFm.format(date);
        Calendar now = Calendar.getInstance();
        boolean isFirstSunday = (now.getFirstDayOfWeek() == Calendar.SUNDAY);
        int weekDay = now.get(Calendar.DAY_OF_WEEK);
        if (isFirstSunday) {
            weekDay = weekDay - 1;
            if (weekDay == 0) {
                weekDay = 7;
            }
        }
        String week = null;
        switch (weekDay) {
            case 1:
                week = new String("星期一");
                break;
            case 2:
                week = new String("星期二");
                break;
            case 3:
                week = new String("星期三");
                break;
            case 4:
                week = new String("星期四");
                break;
            case 5:
                week = new String("星期五");
                break;
            case 6:
                week = new String("星期六");
                break;
            case 7:
                week = new String("星期日");
                break;
            default:
                Date date = new Date();
                SimpleDateFormat dateFm = new SimpleDateFormat("EEEE", Locale.getDefault());//EEEE代表星期，如“星期四”；MMMM代表中文月份，如“七月”；MM代表月份，如“07”；yyyy代表年份，
                week = dateFm.format(date);
                break;
        }
        return week;
    }

}
