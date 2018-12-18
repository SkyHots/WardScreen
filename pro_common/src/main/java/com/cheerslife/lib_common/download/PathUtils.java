package com.cheerslife.lib_common.download;

import android.text.TextUtils;

public class PathUtils {
    public static String getDirPathFromFilepath(String filePath) {
        if (TextUtils.isEmpty(filePath)) {
            return "";
        }
        int lastIndexOf = filePath.lastIndexOf("/");
        return filePath.substring(0, lastIndexOf);
    }

    public static String getFileNameFromFilePath(String filePath) {
        if (TextUtils.isEmpty(filePath)) {
            return "";
        }
        int lastIndexOf = filePath.lastIndexOf("/") + 1;
        return filePath.substring(lastIndexOf, filePath.length());
    }

    public static String join(String... args) {
        StringBuilder builder = new StringBuilder();
        for (String arg : args) {
            builder.append(arg)
                    .append("/");
        }
        builder.deleteCharAt(builder.lastIndexOf("/"));
        return builder.toString();
    }
}
