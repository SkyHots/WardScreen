package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.service.PlatExecutorService;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.tv.serialdog.SerialManager;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Maps;
import com.xicoo.doormanager.DoorDeviceManager;
import com.xicoo.doormanager.model.ClientCallBack;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.IOException;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


/**
 * Author:rent
 * date:2018/10/30
 * des:
 */
public class MainActivity extends BaseActivity {

    private static final String TAG = "MainActivity";
    private Timer mTimer;
    private Handler mHandlerReturnHome;
    private ServiceConnection mConn;

    @Override
    protected void onDestroy() {
        VLog.e("MainActivity", "onDestroy: ");
        try {
            unbindService(mConn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();
        EventUtils.unregist(this);
        if (serialManager != null) {
            serialManager.stopSerial();
        }
        dispose();
        mTimer.cancel();
        mHandlerReturnHome = null;
    }


    static final String FORM_KEY = "MainForm";
    private SerialManager serialManager;
    private Disposable mDisposable;

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        mHandlerReturnHome.removeCallbacksAndMessages(null);
        mHandlerReturnHome.postDelayed(() -> {
            EventUtils.postEvent(new Event.ReturnEvent());
        }, 30000);
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        Log.e(TAG, "isWifiEnabled: " + wifiManager.isWifiEnabled());
        VLog.e("MainActivity", "onCreate: ");
        VLog.i(Plat.PlatConfig.INIT_TAG, "MainActivity onCreate");
        DisplayUtils.hideBottomNav(getWindow());
        super.onCreate(savedInstanceState);
        mHandlerReturnHome = new Handler();
        /*else
            serialManager = new SerialManager();*/

        dispose();
        mDisposable = Observable.interval(0, 20, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> checkPing(),
                        throwable -> Log.e(TAG, "accept: 轮询获取网络状态异常"));


        Intent intent = new Intent();
        intent.setPackage("com.xicoo.doormanager");
        intent.setAction("com.xicoo.doorDevManager.DeviceManagerService");
        mConn = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                Log.e(TAG, "onServiceConnected: ");
                mDoorDeviceManager = DoorDeviceManager.Stub.asInterface(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                Log.e(TAG, "onServiceDisconnected: ");
                mDoorDeviceManager = null;
            }
        };

        boolean bindService = bindService(intent, mConn, Context.BIND_AUTO_CREATE);
        Log.e(TAG, "bindService: " + bindService);
    }

    public static DoorDeviceManager mDoorDeviceManager;

    private Handler mHandler = new Handler();
    private boolean mFlagPing;
    private boolean mIsResume;
    private int mDisconnectCount;

    @SuppressLint("MissingPermission")
    private void checkPing() {
        if (!mIsResume)
            return;

        String ipStr = Plat.DEFAULT_HOST;
        if (AppUtils.isIPAddress(ipStr)) {
            pingIpAddress(ipStr);
            mHandler.postDelayed(() -> {
                if (mFlagPing) {
                    Log.e(TAG, "checkPing: true");
                    mDisconnectCount = 0;
                } else {
                    Log.e(TAG, "checkPing: false");
                    mDisconnectCount++;
                    if (mDisconnectCount == 3) {
                        mDisconnectCount = 0;
                        resetWifi();
                        postWifiDisconnect();
                    }
                }
            }, 5000);

        } else {
            ToastUtils.showShort("服务器ip不合法");
        }
    }

    private void postWifiDisconnect() {
        String deviceID = AppUtils.getMacAddress();
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏";
        String officeID = Plat.OFFICEID;
        String wardID = Plat.WARDID;
        String bedNo = Plat.BEDNO;
        String logType = "NET";
        String logLevel = "WARN";
        String logMsg = Plat.PlatConfig.DOOR ? "门口屏wifi断开连接" : "床头屏wifi断开连接";
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());

        RCRequest.PostWifiBean bean;
        if (Plat.PlatConfig.DOOR) {
            bean = new RCRequest.PostWifiBean(officeID, wardID, deviceType, deviceID, logType, logLevel, logMsg, time);
        } else {
            bean = new RCRequest.PostWifiBean(officeID, wardID, bedNo, deviceType, deviceID, logType, logLevel, logMsg,
                    time);
        }
        Call<RCRespone.LogResponse> call = HttpRestCloudService.getInstance().AddDeviceLogRecord(bean);
        call.enqueue(new Callback<RCRespone.LogResponse>() {
            @Override
            public void onResponse(Call<RCRespone.LogResponse> call, Response<RCRespone.LogResponse> response) {
                Log.e(TAG, "onResponse: 成功");
            }

            @Override
            public void onFailure(Call<RCRespone.LogResponse> call, Throwable t) {
                Log.e(TAG, "onFailure: 失败");
            }
        });
    }

    private void resetWifi() {
        WifiManager wifiManager =
                (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            if (wifiManager.isWifiEnabled()) {
                boolean reconnect = wifiManager.reconnect();
                ToastUtils.showLong(reconnect ? "重连成功" : "重连失败");
            } else {
                wifiManager.setWifiEnabled(true);
                boolean reconnect = wifiManager.reconnect();
                ToastUtils.showLong(reconnect ? "开启wifi之后重连成功" : "开启wifi之后重连失败");
            }
        }
    }

    private void pingIpAddress(String ipAddress) {
        mFlagPing = false;
        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Process process = Runtime.getRuntime().exec("/system/bin/ping -c 1 -w 1 " + ipAddress);

                    /*InputStream input = process.getInputStream();
                    BufferedReader in = new BufferedReader(new InputStreamReader(input));
                    StringBuilder stringBuffer = new StringBuilder();
                    String content = "";
                    while ((content = in.readLine()) != null) {
                        stringBuffer.append(content);
                    }
                    Log.e(TAG, "ping info: " + stringBuffer.toString());*/

                    int status = process.waitFor();
                    mFlagPing = status == 0;
                } catch (IOException | InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void dispose() {
        if (mDisposable != null && !mDisposable.isDisposed()) {
            mDisposable.dispose();
            mDisposable = null;
        }
    }

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }

    @Override
    protected void onCreateInit() {
        Plat.handler.postDelayed(() -> {
            initAlertWindowManager();
        }, 1000);
    }


    private void initAlertWindowManager() {
        AlertWindowManager.getInstance().init(RootPlat.app, this, findViewById(R.id.alert_list));
        /*if (!AlertWindowManager.getInstance().hasInit()) {
            AlertWindowManager.getInstance().init(RootPlat.app, this, findViewById(R.id.alert_list));
            Log.e(TAG, "WindowManager not init ");
        } else {
            Log.e(TAG, "initAlertWindowManager has init ");
        }*/
    }

    View mView;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        if (Plat.IsContextInit) {
            super.onEvent(event);
            if (Plat.PlatConfig.DOOR) {
                // super.onEvent(event);
                //                Random random = new Random();
                //                if (random.nextInt(3) == 0)
                //                    Manage.setFeedDog();
            } else {
                if (mView == null)
                    mView = new View(getApplicationContext());
                P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
                if (doorBed != null && doorBed.getPatientInfo() != null) {
                    // super.onEvent(event);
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

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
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
        mIsResume = true;
        /*getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        new Handler().postDelayed(() -> getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON), 5000);*/
        Settings.System.putInt(getContentResolver(),
                android.provider.Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        mTimer = new Timer();
        mTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
                    @Override
                    public void onResponse(Call<RCRespone.ServerTime> call, Response<RCRespone.ServerTime> response) {
                        try {
                            long time1 = response.body().DATA.ServerTime * 1000;
                            String time2 = response.body().DATA.DormancyConfig;
                            if (time2 != null && time1 != 0) {
                                Log.e(TAG, "息屏时间段: " + time2);
                                String current = TimeUtils.SDF_HOUR_MINITES.format(time1);
                                String begin = time2.substring(0, 5);
                                String end = time2.substring(6);
                                Date now = null;
                                Date beginTime = null;
                                Date endTime = null;
                                try {
                                    now = TimeUtils.SDF_HOUR_MINITES.parse(current);
                                    beginTime = TimeUtils.SDF_HOUR_MINITES.parse(begin);
                                    endTime = TimeUtils.SDF_HOUR_MINITES.parse(end);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                                boolean flag = belongCalendar(now, beginTime, endTime);
                                if (flag) {
                                    Settings.System.putInt(getContentResolver(),
                                            android.provider.Settings.System.SCREEN_OFF_TIMEOUT, 3 * 60 * 1000);
                                } else {
                                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                                    @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                                            pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, TAG);
                                    mWakeLock.acquire(1000);
                                    mWakeLock.release();
                                    Settings.System.putInt(getContentResolver(),
                                            android.provider.Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "onResponse: " + e.getMessage());
                        }
                    }

                    @Override
                    public void onFailure(Call<RCRespone.ServerTime> call, Throwable t) {
                        Log.e(TAG, "onResponse: " + t.getMessage());
                    }
                });
            }
        }, 0, 20 * 1000);
    }

    /**
     * 判断时间是否在时间段内
     *
     * @param nowTime
     * @param beginTime
     * @param endTime
     * @return
     */
    public static boolean belongCalendar(Date nowTime, Date beginTime, Date endTime) {
        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);

        Calendar begin = Calendar.getInstance();
        begin.setTime(beginTime);

        Calendar end = Calendar.getInstance();
        end.setTime(endTime);

        if (date.after(begin) && date.before(end)) {
            return true;
        } else {
            return false;
        }
    }


    @Override
    protected void onPause() {
        super.onPause();
        mIsResume = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        //        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Subscribe
    public void onEvent(Event.GreenLampEvent event) {
        if (event.isOpen) {
            openLamp();
        } else {
            closeLamp();
        }
    }

    // : 2020/4/3 关灯
    private void closeLamp() {
        if (Plat.PlatConfig.DOOR_MANAGER_HANDLER != 100) {
            try {
                if (mDoorDeviceManager != null) {
                    int ledControlClose = mDoorDeviceManager.ledControl(Plat.PlatConfig.DOOR_MANAGER_HANDLER, 998);
                    Log.e(TAG, "green lamp Close: " + (ledControlClose == 0));
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    // : 2020/4/3 开灯
    private void openLamp() {
        try {
            if (mDoorDeviceManager == null) {
                ToastUtils.showShort("绑定AIDL服务失败！检测设备是否安装相关服务！");
                return;
            }
            if (Plat.PlatConfig.DOOR_MANAGER_HANDLER == 100) {
                Plat.PlatConfig.DOOR_MANAGER_HANDLER = mDoorDeviceManager.deviceConnect(new ClientCallBack.Stub() {
                    @Override
                    public void onVoltage(int vol) throws RemoteException {
                        Log.e(TAG, "onVoltage: ");
                    }
                });
                Log.e(TAG, "连接句柄: " + Plat.PlatConfig.DOOR_MANAGER_HANDLER);
            }
            int ledControlOpen = mDoorDeviceManager.ledControl(Plat.PlatConfig.DOOR_MANAGER_HANDLER, 999);
            Log.e(TAG, "green lamp Open: " + (ledControlOpen == 0));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
}
