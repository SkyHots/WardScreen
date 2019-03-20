package com.cheerslife.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Author:rent
 * date:2018/12/19
 * des:没有分类的工具存放
 */
public class Utils {

    /**
     * IP是否正确
     */
    public static boolean isIPMatching(String ip) {
        if(StringUtils.isBlank(ip))
            return false;
        String pattern = "(2(5[0-5]{1}|[0-4]\\d{1})|[0-1]?\\d{1,2})(\\.(2(5[0-5]{1}|[0-4]\\d{1})|[0-1]?\\d{1,2})){3}";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(ip);
        return m.matches();
    }

    public static boolean isPortMatching(String port) {
        if(StringUtils.isBlank(port))
            return false;
        String pattern = "([0-9]|[1-9]\\d{1,3}|[1-5]\\d{4}|6[0-4]\\d{4}|65[0-4]\\d{2}|655[0-2]\\d|6553[0-5])";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(port);
        return m.matches();
    }
}
