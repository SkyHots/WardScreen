package com.cheerslife.lib_common.application;

import android.app.Application;

import com.cheerslife.Plat;


/**
 * Created by Gaopingdong on 2018/1/11.
 */

public class BaseApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Plat.app = this;
    }

}
