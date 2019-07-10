package com.cheerslife.tv.ui.form;

import android.os.Bundle;
import android.util.Log;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.utils.api.DisplayUtils;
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
        eventDataObserver.dispose();
    }


    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(Plat.PlatConfig.INIT_TAG, "MainActivity onCreate");
        super.onCreate(savedInstanceState);
        eventDataObserver = new EventDataObserver();
        eventDataObserver.init(null);
    }

    EventDataObserver eventDataObserver;

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }

    @Override
    protected void onCreateInit() {
        Plat.handler.postDelayed(() -> {
            initAlertWindowManager();
        }, 1000 * 3);
    }

    private void initAlertWindowManager() {
        if (!AlertWindowManager.getInstance().hasInit()) {
            AlertWindowManager.getInstance().init(RootPlat.app, this, findViewById(R.id.alert_list));
        }
    }
}
