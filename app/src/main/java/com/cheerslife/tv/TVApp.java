package com.cheerslife.tv;

import android.content.Context;
import android.os.StrictMode;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.model.nursedoc.NurseShareData;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.mobhelp.BuildConfig;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;


public class TVApp extends BaseApplication {
    private static final String TAG = "TVApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        VLog.i(Plat.PlatConfig.INIT_TAG, "onCreate");
        if (true) {
            DisplayMetrics metric = new DisplayMetrics();
            ((WindowManager) getApplicationContext().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getMetrics(metric);
            int width = metric.widthPixels;  // 屏幕宽度（像素）
            int height = metric.heightPixels;  // 屏幕高度（像素）
            float density = metric.density;  // 屏幕密度（0.75 / 1.0 / 1.5）
            int densityDpi = metric.densityDpi;  // 屏幕密度DPI（120 / 160 / 240）
            Log.e("DisplayMetrics",
                    "width = " + width + ",height = " + height + ", density = " + density + ",densityDpi = " + densityDpi +
                            ", getScreenInch= " + AppUtils.getScreenInch(getApplicationContext()));
        }

        //        StrictMode();
        //        startUI();
        //        SkinManager.getInstance().init(this);
    }

    @Override
    public void initThrid() {
        super.initThrid();
        VLog.i(Plat.PlatConfig.INIT_TAG, "initThrid");
    }

    @Override
    public void initModule() {
        VLog.i(Plat.PlatConfig.INIT_TAG, "initModule");
        //临时写法 ，后期考虑网络数据分段聚合
        if (LogLevel.LOG2)
            VLog.i("------》开始基础网络请求");
        //        HttpRestCloudService.ModelHttp.refresh();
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
