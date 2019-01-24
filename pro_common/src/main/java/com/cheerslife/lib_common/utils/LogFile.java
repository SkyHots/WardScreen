package com.cheerslife.lib_common.utils;

import android.os.Looper;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;

import io.realm.Realm;

/**
 * Author:rent
 * date:2019/1/9
 * des:日志文件保存本地
 */
public class LogFile {

    /**
     * 错误日志保存，，content：错误内容  isShowInApp 是否显示在APP消息板块
     */
    public synchronized static void saveLog(String content, boolean isShowInApp) {
        if (StringUtils.isBlank(content))
            return;
        if(isShowInApp){
            if (Looper.myLooper() != Looper.getMainLooper()) {
                Realm realm = Realm.getDefaultInstance();
                realm.executeTransactionAsync(realm1 -> {
                    P_SystemMessagePojo.Insert insert = new P_SystemMessagePojo.Insert();
                    realm1.insert(insert.title(content).insert());
                }, () -> {
                    realm.close();
                }, error -> {
                    saveLog(error!=null?error.getMessage():"插入系统消息数据错误", false);
                    realm.close();
                });
            }
        }
        String path = Plat.BuildConfig.LOGFILE_PATH + TimeUtils.dateFormat(Plat.INIT_TIME, TimeUtils.SDF_DATE_3) + ".txt";
        StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
        StringBuffer toStringBuffer = new StringBuffer("[").append(traceElement.getFileName())
                .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                .append(traceElement.getMethodName()).append("()").append("]");
        String date = TimeUtils.getNowTimeToString(TimeUtils.SDF_DEFAULT);
        String TAG = "\r\n" + date + "----->" + toStringBuffer.toString() + "\r\n";
        FileUtils.writeFile(path, TAG + content, true);
    }
}
