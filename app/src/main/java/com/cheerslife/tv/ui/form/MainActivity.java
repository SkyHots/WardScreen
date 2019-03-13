package com.cheerslife.tv.ui.form;

import android.Manifest;
import android.os.Bundle;
import android.util.Log;

import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.third.EventUtils;


/**
 * Author:rent
 * date:2018/10/30
 * des:
 */
public class MainActivity extends BaseActivity {
    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventUtils.unregist(this);
    }


    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(Plat.BuildConfig.INIT_TAG, "MainActivity onCreate");
        super.onCreate(savedInstanceState);
        initPermission(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE, Manifest.permission.INTERNET}, this);
    }

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }

    @Override
    protected void onCreateInit() {
    }

}
