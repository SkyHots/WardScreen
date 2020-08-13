package com.cheerslife.tv;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.support.v4.content.ContextCompat;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.FileUtils;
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
            String msg = "width = " + width + ",height = " + height + ", density = " + density + ",densityDpi = " + densityDpi +
                    ", getScreenInch= " + AppUtils.getScreenInch(getApplicationContext());
            Log.e("DisplayMetrics", msg);
            String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() +
                    "/screenArgsLog.txt";
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED)
                FileUtils.writeFile(path, msg);
        }
    }

    @Override
    public void initThrid() {
        super.initThrid();
        VLog.i(Plat.PlatConfig.INIT_TAG, "initThrid");
    }

    @Override
    public void initModule() {
        VLog.i(Plat.PlatConfig.INIT_TAG, "initModule");
        if (LogLevel.LOG2)
            VLog.i("------》开始基础网络请求");
    }

    @Override
    public int getRAWUI() {
        return R.raw.ui;
    }

}
