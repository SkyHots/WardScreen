package com.cheerslife.tv;

import android.os.StrictMode;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.model.nursedoc.NurseShareData;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.mobhelp.BuildConfig;
import com.cheerslife.mobhelp.R;
import com.cheerslife.utils.VLog;


public class TVApp extends BaseApplication {
    private static final String TAG = "TVApplication";

    @Override
    public void onCreate() {
        super.onCreate();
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

    @Override
    public int getRAWUI() {
        return R.raw.ui;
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


}
