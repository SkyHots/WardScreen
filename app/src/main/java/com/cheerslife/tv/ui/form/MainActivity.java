package com.cheerslife.tv.ui.form;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.service.PlatExecutorService;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Response;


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
        if (eventDataObserver != null)
            eventDataObserver.dispose();
    }


    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(Plat.PlatConfig.INIT_TAG, "MainActivity onCreate");
        super.onCreate(savedInstanceState);
        if (!Plat.PlatConfig.DOOR) {
            eventDataObserver = new EventDataObserver();
            eventDataObserver.init(null);
        }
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

    View mView;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        if (Plat.IsContextInit) {
            if (Plat.PlatConfig.DOOR)
                super.onEvent(event);
            else {
                if (mView == null)
                    mView = new View(getApplicationContext());
                P_DoorBed doorBed = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO)
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
                if (doorBed != null && doorBed.getPatientInfo() != null) {
                    super.onEvent(event);
                } else {
                    if (ButtonUtils.isButtonLockInObject(mView, 20 * 1000))
                        return;
                    PlatExecutorService.newSingleThreadExecutor().execute(() -> {
                        Call<RCRespone.DoorWayBedNoInfoRes> call = HttpRestCloudService.getInstance().GetBedInfo(Plat.OFFICEID, Plat.HISBEDNO);
                        try {
                            Response<RCRespone.DoorWayBedNoInfoRes> response = call.execute();
                            if (response.isSuccessful() && response.body() != null
                                    && response.body().CODE == 200 && response.body().DATA != null && response.body().DATA.getPatientInfo() != null) {
                                MainActivity.super.onEvent(event);
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
                }
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
//            Plat.dispose();
//            PlatExecutorService.close();
//            android.os.Process.killProcess(android.os.Process.myPid());
        }
        return false;
    }
}
