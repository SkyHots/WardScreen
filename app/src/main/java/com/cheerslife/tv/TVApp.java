package com.cheerslife.tv;

import android.os.StrictMode;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.model.nursedoc.NurseShareData;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

import java.util.ArrayList;

import static com.cheerslife.plat.ContextIniter.cx;


public class TVApp extends BaseApplication {
    private static final String TAG = "TVApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Plat.INIT_TIME = TimeUtils.getNowTime();
        Log.i(Plat.BuildConfig.INIT_TAG, "TVApp onCreate");
        CrashLogService.getInstance().setOnCrashedListener(crashedListener);
//        StrictMode();
//        startUI();
//        SkinManager.getInstance().init(this);
    }

    @Override
    public void initThrid() {
        super.initThrid();

    }

    @Override
    public void initModule() {

        //临时写法 ，后期考虑网络数据分段聚合
        if (LogLevel.LOG2)
            VLog.i("------》开始基础网络请求");
        HttpRestCloudService.ModelHttp.refresh();
//        HttpRestCloudService.ModelHttp::refresh();
        //初始化各模块分享数据源
        ScheduleShareData.getInstance();
        NurseShareData.getInstance();
    }


    public void startUI() {
        String uiConfig = ResourcesUtils.raw2String(R.raw.ui);
        UIService.getInstance().loadConfig(uiConfig);
    }

    private boolean DEV_MODE = true;

    private void StrictMode() {
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                    .detectCustomSlowCalls() //API等级11，使用StrictMode.noteSlowCode
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()   // or .detectAll() for all detectable problems
                    .penaltyDialog() //弹出违规提示对话框
                    .penaltyLog() //在Logcat 中打印违规异常信息
                    .penaltyFlashScreen() //API等级11
                    .build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects() //API等级11
                    .penaltyLog()
                    .penaltyDeath()
                    .build());
        }
    }

    private CrashLogService.OnCrashedListener crashedListener = log -> android.os.Process.killProcess(android.os.Process.myPid());
}
