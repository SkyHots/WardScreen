package com.cheerslife.lib_common.utils;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2019/1/9
 * des:日志文件保存本地
 */
public class LogFile {

    /**
     * 错误日志保存，，content：错误内容
     */
    public synchronized static void saveLog(String content) {
        if (StringUtils.isBlank(content))
            return;
        String path = Plat.BuildConfig.LOGFILE_PATH + TimeUtils.dateFormat(Plat.INIT_TIME, TimeUtils.SDF_DATE_3)+".txt";
        StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
        StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                .append(traceElement.getMethodName()).append("()").append("]");
        String date = TimeUtils.getNowTimeToString(TimeUtils.SDF_DEFAULT);
        String TAG = "\r\n" + date + "----->" + toStringBuffer.toString() + "\r\n";
        FileUtils.writeFile(path, TAG + content, true);
    }
}
