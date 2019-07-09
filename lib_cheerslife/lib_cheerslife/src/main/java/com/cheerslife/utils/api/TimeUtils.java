package com.cheerslife.utils.api;

import android.text.format.DateUtils;

import com.cheerslife.utils.StringUtils;

import java.text.ParseException;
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
    public static final SimpleDateFormat SDF_DATE_0 = new SimpleDateFormat(
            "yyyy-MM-dd HH:mm", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE_2 = new SimpleDateFormat(
            "yyyy/MM/dd", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE_3 = new SimpleDateFormat(
            "yyyy-MM-dd-HH-mm-ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE_2_HOUR_MIN_SEC = new SimpleDateFormat(
            "yyyy/MM/dd HH:mm:ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_DATE_4 = new SimpleDateFormat(
            "yyyy-MM", Locale.getDefault());
    public static final SimpleDateFormat SDF_MMDD= new SimpleDateFormat(
            "MM-dd", Locale.getDefault());
    public static final SimpleDateFormat SDF_TIME = new SimpleDateFormat(
            "HH:mm:ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_HOUR_MINITES = new SimpleDateFormat(
            "HH:mm", Locale.getDefault());
    public static final SimpleDateFormat SDF_MINITES = new SimpleDateFormat(
            "mm", Locale.getDefault());
    public static final SimpleDateFormat SDF_SECONDS = new SimpleDateFormat(
            "ss", Locale.getDefault());
    public static final SimpleDateFormat SDF_MM = new SimpleDateFormat(
            "MM", Locale.getDefault());
    public static final SimpleDateFormat SDF_dd = new SimpleDateFormat(
            "dd", Locale.getDefault());

    public static String format(Date date, SimpleDateFormat format) {
        try {
            return format.format(date);
        } catch (Exception e) {
            return "";
        }
    }

    public static String getNowTimeToString(SimpleDateFormat simpleDateFormat) {
        if (simpleDateFormat == null)
            return "";
        try {
            Date date = new Date(getNowTime());
            return simpleDateFormat.format(date);
        } catch (Exception e) {
            return "";
        }
    }

    public static long getNowTime() {
        ///return Calendar.getInstance().getTimeInMillis();
        //return new Date().getTime();
        return System.currentTimeMillis();//速度最快
    }

    public static String getNowFormatTime(SimpleDateFormat format) {
        return format.format(getNowTime());
    }


    public static String getFormatTimeString(String date, SimpleDateFormat format) {
        if (StringUtils.isBlank(date))
            return "";
        try {
            Date time = format.parse(date);
            return format(time, format);
        } catch (ParseException e) {
            return "";
        }
    }


    /**
     * 获取指定月份时间
     */
    public static Date getBeforMonth(int n) {
        Date dNow = new Date();   //当前时间
        Calendar calendar = Calendar.getInstance(); //得到日历
        calendar.setTime(dNow);//把当前时间赋给日历
        calendar.add(Calendar.MONTH, -n);  //设置为前n月
        return calendar.getTime();
    }

    /**
     * 根据传入的时间转换具体星期
     */
    public static int getWeekFronDay(Date date) {
        if (date == null) return 0;
        Calendar cal = Calendar.getInstance(); // 获得一个日历
        cal.setTime(date);
        String week = getWeek(cal);
        if ("星期一".equalsIgnoreCase(week))
            return 1;
        else if ("星期二".equalsIgnoreCase(week))
            return 2;
        else if ("星期三".equalsIgnoreCase(week))
            return 3;
        else if ("星期四".equalsIgnoreCase(week))
            return 4;
        else if ("星期五".equalsIgnoreCase(week))
            return 5;
        else if ("星期六".equalsIgnoreCase(week))
            return 6;
        else
            return 7;
    }

    /**
     * 根据传入的时间转换具体星期
     */
    public static int getWeekFronDay(String datetime) {
        Calendar cal = Calendar.getInstance(); // 获得一个日历
        Date datet = null;
        try {
            datet = SDF_DATE.parse(datetime);
            cal.setTime(datet);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return getWeekFronDay(datet);
    }

    public static String dateFormat(long date, String format) {
        SimpleDateFormat formatter = new SimpleDateFormat(format, Locale.getDefault());
        return formatter.format(new Date(date));
    }

    public static String dateFormat(Date date, String format) {
        SimpleDateFormat formatter = new SimpleDateFormat(format, Locale.getDefault());
        return formatter.format(date);
    }

    public static String dateFormat(Date date, SimpleDateFormat format) {
        return format.format(date);
    }

    public static String dateFormat(long date, SimpleDateFormat format) {
        return format.format(date);
    }

    /**
     * 获取现在星期
     */
    public static String getNowWeek() {
//        Date date = new Date();
//        SimpleDateFormat dateFm = new SimpleDateFormat("EEEE", Locale.getDefault());//EEEE代表星期，如“星期四”；MMMM代表中文月份，如“七月”；MM代表月份，如“07”；yyyy代表年份，
//        return dateFm.format(date);
        Calendar now = Calendar.getInstance();
        return getWeek(now);
    }

    public static String getWeek(Calendar calendar) {
        boolean isFirstSunday = (calendar.getFirstDayOfWeek() == Calendar.SUNDAY);
        int weekDay = calendar.get(Calendar.DAY_OF_WEEK);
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

    /**
     * 根据传入的时间获取距离现在的天数
     */
    public static short getDaysBeforeNow(Date date) {
        long time = getNowTime() - date.getTime();
        int days = (int) (time / (1000 * 3600 * 24));
        return (short) (days > 0 ? days : 0);
    }

    /**
     * 判断是不是今天日期
     */
    public static boolean isToday(String timeInMillis) throws ParseException {
        Date date = SDF_DATE.parse(timeInMillis);
        return DateUtils.isToday(date.getTime());
    }

    public static boolean isToday(long timeInMillis) {
        return DateUtils.isToday(timeInMillis);
    }


    /**
     * 根据生日获取年龄
     */
    public static short getAge(Date birthDay) throws IllegalArgumentException {
        if (birthDay == null)
            return 0;
        Calendar cal = Calendar.getInstance();
        if (cal.before(birthDay)) {
            throw new IllegalArgumentException(
                    "The birthDay is before Now.It's unbelievable!");
        }
        short yearNow = (short) cal.get(Calendar.YEAR);
        cal.setTime(birthDay);

        short yearBirth = (short) cal.get(Calendar.YEAR);
        short age = (short) (yearNow - yearBirth);
        age = age <= 1 ? age : (short) (age - 1);
        return age > 0 ? age : 0;
    }

}
