package com.cheerslife.lib_common.application;

import android.app.Application;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;
import com.tencent.smtt.sdk.QbSdk;


/**
 * Created by Gaopingdong on 2018/1/11.
 */

public abstract class BaseApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Plat.app = this;
        Plat.init(this);
        initThrid();
        initModule();
    }


    public void initThrid() {
//        initTbsX5();
    }

    public void initTbsX5() {
        //搜集本地tbs内核信息并上报服务器，服务器返回结果决定使用哪个内核。

        QbSdk.PreInitCallback cb = new QbSdk.PreInitCallback() {

            @Override
            public void onViewInitFinished(boolean arg0) {
                //x5內核初始化完成的回调，为true表示x5内核加载成功，否则表示x5内核加载失败，会自动切换到系统内核。
                if (LogLevel.LOG1)
                    VLog.i("5內核初始化完成 onViewInitFinished is  " + arg0);
            }

            @Override
            public void onCoreInitFinished() {
            }
        };
        //x5内核初始化接口
        QbSdk.initX5Environment(getApplicationContext(), cb);
    }

    public abstract void initModule();
}
