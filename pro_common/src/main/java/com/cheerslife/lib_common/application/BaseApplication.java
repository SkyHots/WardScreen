package com.cheerslife.lib_common.application;

import android.app.Application;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;
import com.tencent.bugly.crashreport.CrashReport;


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

    @Override
    public void onTerminate() {
        super.onTerminate();
        if (LogLevel.LOG1)
            VLog.i("onTerminate ");
        Plat.dispose();
    }

    public void initThrid() {
//        initTbsX5();
        CrashReport.initCrashReport(getApplicationContext(), "f7247c8bcb", true);
    }

//    public void initTbsX5() {
//        //搜集本地tbs内核信息并上报服务器，服务器返回结果决定使用哪个内核。
//
//        QbSdk.PreInitCallback cb = new QbSdk.PreInitCallback() {
//
//            @Override
//            public void onViewInitFinished(boolean arg0) {
//                //x5內核初始化完成的回调，为true表示x5内核加载成功，否则表示x5内核加载失败，会自动切换到系统内核。
//                if (LogLevel.LOG1)
//                    VLog.i("5內核初始化完成 onViewInitFinished is  " + arg0);
//            }
//
//            @Override
//            public void onCoreInitFinished() {
//                if (LogLevel.LOG1)
//                    VLog.i("5內核初始化完成 onCoreInitFinished is  ");
//            }
//        };
//        QbSdk.setTbsListener(new TbsListener() {
//            @Override
//            public void onDownloadFinish(int i) {
//                if (LogLevel.LOG1)
//                    VLog.i("5內核下载 onDownloadFinish   " + i);
//            }
//
//            @Override
//            public void onInstallFinish(int i) {
//                if (LogLevel.LOG1)
//                    VLog.i("5內核下载 onInstallFinish   " + i);
//            }
//
//            @Override
//            public void onDownloadProgress(int i) {
//                if (LogLevel.LOG1)
//                    VLog.i("5內核下载 onDownloadProgress  " + i);
//            }
//        });
//        if (LogLevel.LOG1)
//            VLog.i("5內核初始化完成 QbSdk.getDownloadWithoutWifi()   " + QbSdk.getDownloadWithoutWifi());
//        //x5内核初始化接口
//        QbSdk.initX5Environment(getApplicationContext(), cb);
//    }

    public abstract void initModule();
}
