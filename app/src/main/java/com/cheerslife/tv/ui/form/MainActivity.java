package com.cheerslife.tv.ui.form;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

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
import com.cheerslife.tv.serialdog.SerialManager;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Maps;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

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
        VLog.e("MainActivity", "onDestroy: ");
        super.onDestroy();
        EventUtils.unregist(this);
        if (eventDataObserver != null)
            eventDataObserver.dispose();
        if (serialManager != null) {
            serialManager.stopSerial();
        }
    }


    static final String FORM_KEY = "MainForm";
    private SerialManager serialManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        VLog.e("MainActivity", "onCreate: ");
        VLog.i(Plat.PlatConfig.INIT_TAG, "MainActivity onCreate");
        DisplayUtils.hideBottomNav(getWindow());
        super.onCreate(savedInstanceState);
        if (!Plat.PlatConfig.DOOR) {
            eventDataObserver = new EventDataObserver();
            eventDataObserver.init(null);
        } /*else
            serialManager = new SerialManager();*/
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
            if (Plat.PlatConfig.DOOR) {
                super.onEvent(event);
                //                Random random = new Random();
                //                if (random.nextInt(3) == 0)
                //                    Manage.setFeedDog();
            } else {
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
                        Call<RCRespone.DoorWayBedNoInfoRes> call = HttpRestCloudService.getInstance().GetBedInfo(Plat.OFFICEID,
                                Plat.HISBEDNO);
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        //  Manage.setFeedDog();
        //        collectDeviceInfo(this);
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

    Map<String, String> infos = Maps.newHashMap();

    private void collectDeviceInfo(Context ctx) {
        try {
            PackageManager pm = ctx.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(ctx.getPackageName(),
                    PackageManager.GET_ACTIVITIES);
            if (pi != null) {
                String versionName = pi.versionName == null ? "null"
                        : pi.versionName;
                String versionCode = pi.versionCode + "";
                infos.put("versionName", versionName);
                infos.put("versionCode", versionCode);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        Field[] fields = Build.class.getDeclaredFields();
        for (Field field : fields) {
            try {
                field.setAccessible(true);
                infos.put(field.getName(), field.get(null).toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        VLog.i("123", "1321313");
    }

    @Override
    protected void onResume() {
        super.onResume();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onStop() {
        super.onStop();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
}
