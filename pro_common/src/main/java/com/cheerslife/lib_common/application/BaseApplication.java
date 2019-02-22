package com.cheerslife.lib_common.application;

import android.app.Application;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.VLog;
import com.tencent.bugly.crashreport.CrashReport;

import java.util.ArrayList;

import static com.cheerslife.plat.Plat.OFFICEID;


/**
 * Created by Gaopingdong on 2018/1/11.
 */

public abstract class BaseApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Plat.app = this;

//        Plat.init(this);
//        initThrid();
//        initModule();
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
        initRabbit();
        CrashReport.initCrashReport(getApplicationContext(), "f7247c8bcb", true);
    }

    private void initRabbit() {
        ArrayList<String> routKey = new ArrayList<>();
        routKey.add("lifescreen.datacenter.nurseitem." + OFFICEID);
        routKey.add("lifescreen.datacenter.patientinfo.O000000003." + OFFICEID);
        routKey.add("lifescreen.datacenter.medorder.O000000003." + OFFICEID);
        routKey.add("CallControl." + OFFICEID + ".#");
        routKey.add("CallEvent." + OFFICEID + ".#");
        RabbitConfig config = new RabbitConfig.Builder()
                .host("smarthospital.cvte.com")
                .rotingKeyArray(routKey)
                .exchange("SmartScreenBus")
                .port(5672)
                .subscriber(SubscriberManager.getInstance())
                .userName("nursecenter")
                .password("nursecenter")
                .type("topic")
                .build();
        RabbitMQManager.getInstance().init(config);
        RabbitMQManager.getInstance().connectMQ();
    }



    public abstract void initModule();
}
