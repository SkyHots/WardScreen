package com.cheerslife.lib_common.application;

import android.app.Application;

import com.cheerslife.plat.Plat;


/**
 * Created by Gaopingdong on 2018/1/11.
 */

public abstract class BaseApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Plat.app = this;
        Plat.init(this);
        initModule();
    }

    public abstract void initModule();
}
