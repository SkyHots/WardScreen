
package com.cheerslife.lib_common.application;

import android.app.Application;
import android.util.Log;

import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.TimeUtils;

import java.util.ArrayList;


/**
 * Created by Gaopingdong on 2018/1/11.
 */
public abstract class BaseApplication extends Application {
    private CrashLogService.OnCrashedListener crashedListener = log -> android.os.Process.killProcess(android.os.Process.myPid());

    @Override
    public void onCreate() {
        super.onCreate();
        VLog.i(Plat.PlatConfig.INIT_TAG, "BaseApplication  onCreate");
        Plat.app = this;
        Plat.INIT_TIME = TimeUtils.getNowTime();
        Log.i(Plat.PlatConfig.INIT_TAG, "TVApp onCreate");
        CrashLogService.getInstance().setOnCrashedListener(crashedListener);
    }

    public void initThrid() {
        initRabbit();
    }

    public static void initRabbit() {
        ArrayList<String> routKey = new ArrayList<>();
        routKey.add("CallEvent." + Plat.OFFICEID + "." + Plat.WARDID + ".#");
        RabbitConfig config = new RabbitConfig.Builder()
                .host(Plat.DEFAULT_HOST)
                .rotingKeyArray(routKey)
                .exchange("SmartScreenBus")
                .port(5672)
                .subscriber(SubscriberManager.getInstance())
                .userName("lifescreen")
                .password("lifescreen")
                .type("topic")
                .build();
        RabbitMQManager.getInstance().init(config);
        RabbitMQManager.getInstance().connectMQ();
    }

    public void startUI() {
        String uiConfig = ResourcesUtils.raw2String(getRAWUI());
        UIService.getInstance().loadConfig(uiConfig);
    }

    public abstract void initModule();

    public abstract int getRAWUI();
}

