package com.cheerslife.tv;

import android.util.Log;

import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ResourcesUtils;

import java.util.Timer;
import java.util.TimerTask;


public class TVApp extends BaseApplication {
    private static final String TAG = "TVApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: ");
        startUI();
//        SkinManager.getInstance().init(this);
    }

    @Override
    public void initThrid() {
        super.initThrid();
    }

    @Override
    public void initModule() {
        NurseCloudService.initRestfulApi();
        HttpRestCloudService.initRestfulApi();
        HttpRestCloudService.findPatients(new RCRequest(Plat.OFFICEID), null);
        HttpRestCloudService.findPatientCost(new RCRequest(Plat.OFFICEID), null);
    }

    protected void startUI() {
        String uiConfig = ResourcesUtils.raw2String(R.raw.ui);
        UIService.getInstance().loadConfig(uiConfig);
    }
}
