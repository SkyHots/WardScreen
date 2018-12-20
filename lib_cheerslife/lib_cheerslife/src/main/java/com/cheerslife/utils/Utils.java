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
        String pattern = "(2(5[0-5]{1}|[0-4]\\d{1})|[0-1]?\\d{1,2})(\\.(2(5[0-5]{1}|[0-4]\\d{1})|[0-1]?\\d{1,2})){3}";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(ip);
        return m.matches();
    }
}
