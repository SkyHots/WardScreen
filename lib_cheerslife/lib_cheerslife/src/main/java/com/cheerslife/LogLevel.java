package com.cheerslife;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public final class LogLevel {
    public static final boolean LOG1 = true;//最高 APP正式版本也打开
    public static boolean LOG2 = BuildConfig.enableLog;//开发阶段长期打开
    public static boolean LOG3 = BuildConfig.DEBUG;//临时性打开
}
