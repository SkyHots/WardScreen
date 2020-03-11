package com.cheerslife.plat;

import android.app.Application;
import android.content.Context;

import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.tencent.mmkv.MMKV;

/**
 * Author:rent
 * date:2018/11/5
 * des: 平台框架容器
 */
public class ContextIniter {
    public static Context cx;
    private static final String TAG = "ContextIniter";

    public static void init(Application cx) {
        synchronized (ContextIniter.class) {
            if (ContextIniter.cx != null)
                return;
            ContextIniter.cx = cx;
        }
        ToastUtils.init(cx);
        ResourcesUtils.init(cx);
        PreferenceUtils.init(cx);
        CrashLogService.getInstance().init(cx);

        String rootDir = MMKV.initialize(cx);
        VLog.e("mmkv root: ",rootDir);
    }
}
