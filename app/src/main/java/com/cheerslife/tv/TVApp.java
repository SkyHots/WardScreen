package com.cheerslife.tv;

import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;


public class TVApp extends BaseApplication {

    @Override
    public void onCreate() {
        super.onCreate();
        VLog.i(Plat.PlatConfig.INIT_TAG, "onCreate");
    }

    @Override
    public void initThrid() {
        super.initThrid();
        VLog.i(Plat.PlatConfig.INIT_TAG, "initThrid");
    }

    @Override
    public void initModule() {
        VLog.i(Plat.PlatConfig.INIT_TAG, "initModule");
    }

    @Override
    public int getRAWUI() {
        return R.raw.ui;
    }

}
