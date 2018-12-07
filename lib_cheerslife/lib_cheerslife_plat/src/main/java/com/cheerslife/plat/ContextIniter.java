package com.cheerslife.plat;

import android.app.Application;
import android.content.Context;

import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.ToastUtils;

/**
 * Author:rent
 * date:2018/11/5
 * des: 平台框架容器
 */
public class ContextIniter {
    public static Context cx;

    public static void init(Application cx) {
        synchronized (ContextIniter.class) {
            if (ContextIniter.cx != null)
                return;
            ContextIniter.cx = cx;
        }
        ToastUtils.init(cx);
        ResourcesUtils.init(cx);
        PreferenceUtils.init(cx);
        RestfulService.getInstance().init(cx);

    }
}
