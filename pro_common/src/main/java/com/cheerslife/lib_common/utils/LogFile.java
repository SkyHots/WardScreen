package com.cheerslife.lib_common.utils;


import com.cheerslife.RootPlat;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.plat.service.PlatExecutorService;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.TimeUtils;

import java.util.concurrent.ExecutorService;

/**
 * Author:rent
 * date:2019/1/9
 * des:日志文件保存本地
 */
public class LogFile {
    static private ExecutorService singleThreadExecutor;

    /**
     * 错误日志保存，，content：错误内容  isShowInApp 是否显示在APP消息板块
     */
    public synchronized static void saveLog(String content, boolean isShowInApp) {
        if (singleThreadExecutor == null)
            singleThreadExecutor = PlatExecutorService.newSingleThreadExecutor();
        singleThreadExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (StringUtils.isBlank(content) || !Plat.ISPERMISSION)
                    return;
                if (false && isShowInApp) {
                    Plat.handler.post(() ->
                            Plat.getRealm().executeTransactionAsync(realm1 -> {
                                P_SystemMessagePojo.Insert insert = new P_SystemMessagePojo.Insert();
                                realm1.insert(insert.title(content).insert());
                            }));
                }

                String path = Plat.PlatConfig.LOGFILE_PATH + TimeUtils.dateFormat(Plat.INIT_TIME, TimeUtils.SDF_DATE_3) + ".txt";
                String date = TimeUtils.getNowTimeToString(TimeUtils.SDF_DEFAULT);
                StackTraceElement traceElement = ((new Exception()).getStackTrace())[1];
                StringBuffer buffer = new StringBuffer("[").append(traceElement.getFileName())
                        .append(" | ").append(traceElement.getLineNumber()).append(" | ")
                        .append(traceElement.getMethodName()).append("()").append("]");
                String TAG = "\r\n" + date + "----->" + buffer.toString() + "\r\n";
                FileUtils.writeFile(path, TAG + content, true);
            }
        });
    }

    public static void asynSaveLog(String content, boolean isShowInApp) {
        saveLog(content, isShowInApp);
    }

    public static void OutPutAndSave(String msg, String content) {
        VLog.i(msg, content);
        saveLog(content, false);
    }
}
