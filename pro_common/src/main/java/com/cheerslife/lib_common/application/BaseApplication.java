
package com.cheerslife.lib_common.application;

import android.app.Application;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.io.clouds.pojos.mq.MqConfigEntity;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.tencent.bugly.crashreport.CrashReport;

import java.util.ArrayList;
import java.util.List;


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

    public static void initRabbit() {

        /*Call<RCRespone.GetScreenMQ> call = HttpRestCloudService.getInstance()
                .getIsRegist2("S44338000218");
        call.enqueue(new RCRetrofitCallback<RCRespone.GetScreenMQ>(null) {
            @Override
            protected boolean afterSuccess(RCRespone.GetScreenMQ paramAnonymousWrapperResponse) {
                if (paramAnonymousWrapperResponse.DATA == null)
                    return super.afterSuccess(paramAnonymousWrapperResponse);
                if (true || LogLevel.LOG3) {
                    Log.i("20190517", paramAnonymousWrapperResponse.DATA.toString());
                }
                if (((RegistResponse) paramAnonymousWrapperResponse.DATA).MqConfig != null) {
                    startMQManager(((RegistResponse) paramAnonymousWrapperResponse.DATA).MqConfig,
                            ((RegistResponse) paramAnonymousWrapperResponse.DATA).MqHeartBeatRoutingKey,
                            ((RegistResponse) paramAnonymousWrapperResponse.DATA).MqCallControlRoutingKey,
                            ((RegistResponse) paramAnonymousWrapperResponse.DATA).MqRoutingKeyArray, Plat.OFFICEID);
                }

                return super.afterSuccess(paramAnonymousWrapperResponse);
            }

            @Override
            public void onFailure(Call<RCRespone.GetScreenMQ> call, Throwable t) {
                super.onFailure(call, t);
                if (true || LogLevel.LOG3)
                    Log.i("20190517", " getIsRegist2 error");
                ArrayList<String> routKey = new ArrayList<>();
                routKey.add("CallControl." + Plat.OFFICEID + ".#");
                routKey.add("CallEvent." + Plat.OFFICEID + ".#");
                RabbitConfig config = new RabbitConfig.Builder()
                        .host("47.102.117.20")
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
        });*/
        if (!Plat.PlatConfig.DOOR)
            return;
        ArrayList<String> routKey = new ArrayList<>();
        routKey.add("CallControl." + Plat.OFFICEID + ".#");
        routKey.add("CallEvent." + /*Plat.OFFICEID +*/ "O000000056.#");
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

    public void startMQManager(MqConfigEntity paramMqConfigEntity, String paramString1, String paramString2,
                               List<String> paramList, String paramString3) {
        RabbitConfig config = new RabbitConfig.Builder().userName(paramMqConfigEntity.UserName)
                .password(paramMqConfigEntity.Password)
                .host("47.102.117.20")
                .port(paramMqConfigEntity.Port)
                .type("topic")
                .rotingKeyArray(paramList)
                .subscriber(SubscriberManager.getInstance())
                .callControlRoutingKey(paramString2)
                .heartbeatRoutingKey(paramString1)
                .exchange(paramMqConfigEntity.Exchange)
                .build();
        RabbitMQManager.getInstance().init(config);
        RabbitMQManager.getInstance().connectMQ();
    }

    public abstract void initModule();

    public abstract int getRAWUI();
}

