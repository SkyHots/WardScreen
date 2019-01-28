package com.cheerslife.lib_common.utils;

import android.Manifest;
import android.os.Looper;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.ui.service.UIService;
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
        if (StringUtils.isBlank(content) || !Plat.ISPERMISSION)
            return;
        if (isShowInApp) {
            if (Looper.getMainLooper().getThread() == Thread.currentThread()) {
                Plat.handler.post(() -> Plat.getRealm().executeTransactionAsync(realm1 -> {
                    P_SystemMessagePojo.Insert insert = new P_SystemMessagePojo.Insert();
                    realm1.insert(insert.title(content).insert());
                }));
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
