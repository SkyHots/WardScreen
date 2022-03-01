package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.RemoteException;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.utils.ScreenHelper;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.SystemConfig;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.pro_bed.BedPageKey;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.gson.Gson;
import com.xicoo.bedmanager.BedDeviceManager;
import com.xicoo.bedmanager.model.CallStateChange;
import com.xicoo.doormanager.DoorDeviceManager;
import com.xicoo.doormanager.model.ClientCallBack;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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
    View mView;
    private Handler mHandlerReturnHome;
    private ServiceConnection mConn;

    private RCRequest.PostWifiBean mNetBean;
    private long mCurrentTime;

    private static final String FORM_KEY = "MainForm";
    private Disposable mDisposable;

    private int mDisconnectCount;

    public static int mBedDeviceConnect;

    @Override
    protected void onDestroy() {
        try {
            if (Plat.PlatConfig.DOOR && mDoorDeviceManager != null) {
                mDoorDeviceManager.deviceDisConnect(Plat.PlatConfig.DOOR_HANDLER);
            } else if (!Plat.PlatConfig.DOOR && mBedDeviceManager != null) {
                mBedDeviceManager.deviceDisConnect(mBedDeviceConnect);
            }
            unbindService(mConn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        dispose();
        mHandlerReturnHome.removeCallbacksAndMessages(null);
        ControlManager.cancelPolling();
        super.onDestroy();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        mHandlerReturnHome.removeCallbacksAndMessages(null);
        mHandlerReturnHome.postDelayed(() -> {
            boolean doorComing = UIService.getInstance().isCurrentPage("DoorComing");
            if (!doorComing) {
                EventUtils.postEvent(new Event.ReturnEvent());
            }
        }, 30000);
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void onBackPressed() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DisplayUtils.hideBottomNav(getWindow());
        super.onCreate(savedInstanceState);
        mHandlerReturnHome = new Handler();
        dispose();
        mDisposable = Observable.interval(0, 60, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> checkNet(),
                        throwable -> Log.e(TAG, "accept: 轮询获取网络状态异常"));

        // TODO: 2021/1/11 定时检查启动服务

        //        Disposable subscribe = Observable.interval(60, 60, TimeUnit.SECONDS)
        //                .subscribeOn(Schedulers.newThread())
        //                .observeOn(AndroidSchedulers.mainThread())
        //                .subscribe(aLong -> ControlManager.startUpdateService(MainActivity.this),
        //                                        throwable -> Log.e(TAG, "轮训启动升级服务失败, " + throwable.getMessage()));

        if (Plat.PlatConfig.DOOR)
            initDoorDeviceManager();
        else
            initBedDeviceManager();
        ScreenHelper.setScreenMode(this, 0);
        setNoSound();
        ControlManager.runPolling();
    }

    private void setNoSound() {
        AudioManager mAudioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        mAudioManager.setStreamVolume(AudioManager.STREAM_SYSTEM, 0, 0);
        mAudioManager.setStreamVolume(AudioManager.STREAM_RING, 0, 0);
        mAudioManager.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 0, 0);
        mAudioManager.setStreamVolume(AudioManager.STREAM_ALARM, 0, 0);
        mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
    }

    @Subscribe
    public void onEvent(Event.HungUpEvent event) {
        try {
            mBedDeviceManager.callStop(mBedDeviceConnect);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private long mTime = 0;
    private long mFinishTime = 0;

    private void initBedDeviceManager() {
        Intent intent = new Intent();
        intent.setPackage("com.xicoo.bedDevManager");
        intent.setAction("com.xicoo.bedDevManager.DeviceManagerService");
        mConn = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mBedDeviceManager = BedDeviceManager.Stub.asInterface(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                mBedDeviceManager = null;
            }
        };

        bindService(intent, mConn, Context.BIND_AUTO_CREATE);

        new Handler().postDelayed(() -> {
            try {
                if (mBedDeviceManager != null) {
                    Log.e(TAG, "initBedDeviceManager: != null");
                    int time = P_FindOfficeConfig.FindCallTimeConfig();
                    mBedDeviceConnect = mBedDeviceManager.deviceConnect(new CallStateChange.Stub() {
                        @Override
                        public void onKey() {
                            Log.e(TAG, "onKey: ");
                        }

                        @Override
                        public void onCallSpeaking() {
                            Log.e(TAG, "onCallSpeaking: ");
                        }

                        @Override
                        public void onCallFinished() {
                            Log.e(TAG, "onCallFinished: ");
                            long currentTime = System.currentTimeMillis();
                            long deltaTime = currentTime - mFinishTime;
                            if (deltaTime > time * 1000) {
                                mFinishTime = currentTime;
                                CallEventEntity entity = new CallEventEntity();
                                CallEventHeaderEntity header1 = new CallEventHeaderEntity();
                                header1.setActionType(1);
                                header1.setMessageType(4);
                                header1.setSender("Server");
                                entity.setHeader(header1);
                                CallEventBodyEntity body = new CallEventBodyEntity();
                                body.setBedNo(Plat.BEDNO);
                                body.setWardID(Plat.WARDID);
                                body.setWardName(Plat.WARDNAME);
                                body.setHisBedNo(Plat.HISBEDNO);
                                body.setOfficeID(Plat.OFFICEID);
                                entity.setBody(body);

                                Log.e(TAG, "sendEntity: " + new Gson().toJson(entity));
                                String routingKey = "CallEvent." + Plat.OFFICEID + "." + Plat.WARDID + ".#";
                                Log.e(TAG, "routingKey: " + routingKey);
                                RabbitMQManager.getInstance().publish(entity, routingKey);

                                try {
                                    mBedDeviceManager.callStop(mBedDeviceConnect);
                                } catch (RemoteException e) {
                                    e.printStackTrace();
                                }
                            } else {
                                Log.e(TAG, "无效挂断");
                            }
                        }

                        @Override
                        public void onCallRinging() {
                            long currentTime = System.currentTimeMillis();
                            long deltaTime = currentTime - mTime;
                            if (deltaTime > time * 1000) {
                                mTime = currentTime;
                                mFinishTime = 0;
                                CallEventEntity entity = new CallEventEntity();
                                CallEventHeaderEntity header1 = new CallEventHeaderEntity();
                                header1.setActionType(1);
                                header1.setMessageType(1);
                                header1.setSender("Server");
                                entity.setHeader(header1);
                                CallEventBodyEntity body = new CallEventBodyEntity();
                                body.setBedNo(Plat.BEDNO);
                                body.setWardID(Plat.WARDID);
                                body.setWardName(Plat.WARDNAME);
                                body.setHisBedNo(Plat.HISBEDNO);
                                body.setOfficeID(Plat.OFFICEID);
                                entity.setBody(body);

                                Log.e(TAG, "sendEntity: " + new Gson().toJson(entity));
                                String routingKey = "CallEvent." + Plat.OFFICEID + "." + Plat.WARDID + ".#";
                                RabbitMQManager.getInstance().publish(entity, routingKey);
                                screenOn();
                            } else {
                                Log.e(TAG, getString(R.string.clickInvaliable));
                            }
                        }
                    });
                } else {
                    Log.e(TAG, "initBedDeviceManager: == null");
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }, 2000);
    }

    private void screenOn() {
        PowerManager pm = (PowerManager) Plat.app.getSystemService(Context.POWER_SERVICE);
        @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, TAG);
        mWakeLock.acquire(1000);
        mWakeLock.release();
        Settings.System.putInt(Plat.app.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        UIService.getInstance().popBack();
    }

    public static DoorDeviceManager mDoorDeviceManager;
    public static BedDeviceManager mBedDeviceManager;

    private void initDoorDeviceManager() {
        Intent intent = new Intent();
        intent.setPackage("com.xicoo.doormanager");
        intent.setAction("com.xicoo.doorDevManager.DeviceManagerService");
        mConn = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mDoorDeviceManager = DoorDeviceManager.Stub.asInterface(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                mDoorDeviceManager = null;
            }
        };

        bindService(intent, mConn, Context.BIND_AUTO_CREATE);
    }

    private void checkNet() {
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(@NonNull Call<RCRespone.ServerTime> call,
                                   @NonNull Response<RCRespone.ServerTime> response) {
                if (!response.isSuccessful()) {
                    onFailure(null, null);
                    return;
                }
                postDisconnectInfo();
                mDisconnectCount = 0;
                //更新息屏时间
                try {
                    RCRespone.ServerTime body = response.body();
                    mCurrentTime = body.DATA.ServerTime * 1000;
                    Plat.SERVER_TIME = mCurrentTime;
                    List<SystemConfig> list = MMKVUtils.readSystemConfigList();

                    String time2 = (String) getScreenOffTime(list)[0];
                    boolean isTest = (boolean) getScreenOffTime(list)[1];
                    if (!TextUtils.isEmpty(time2) && mCurrentTime != 0) {
                        Log.e(TAG, "息屏时间段: " + time2);
                        String current = TimeUtils.SDF_HOUR_MINITES.format(new Date(mCurrentTime));
                        String begin = time2.substring(0, 5);
                        String end = time2.substring(6);
                        boolean flag = ScreenHelper.belongCalendar(current, begin, end);
                        if (flag) {
                            // 2021/10/11 呼叫之后等x分钟之后才可以息屏
                            int time = P_FindOfficeConfig.getCallScreenOnTime();
                            if (System.currentTimeMillis() - Plat.LAST_CALL_TIME >= time * 60 * 1000) {
                                //                                UIService.getInstance().popBack();
                                UIService.getInstance().postPage(BedPageKey.ScreenProtectPage);
                            }
                        } else {
                            Log.e(TAG, "onResponse: 亮屏------------------------------------------------");
                            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                            @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                                    pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                                            TAG);
                            mWakeLock.acquire(1000);
                            mWakeLock.release();
                            Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
                            UIService.getInstance().returnHome();
                            ScreenHelper.saveScreenBrightness(MainActivity.this, 255);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "onResponse: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(@NonNull Call<RCRespone.ServerTime> call, @NonNull Throwable t) {
                mDisconnectCount++;
                if (mDisconnectCount == P_FindOfficeConfig.FindWifiReconnectConfig()) {
                    mDisconnectCount = 0;
                    WifiHelper.resetWifi();
                    saveDisconnectInfo();
                }
            }
        });
    }

    @Nullable
    private Object[] getScreenOffTime(List<SystemConfig> list) {
        String testScreenOffTime = null;
        for (SystemConfig config : list) {
            if ("床头屏临时测试休眠时间".equals(config.ConfigName)) {
                testScreenOffTime = config.ConfigValue;
            }
        }
        String time2 = null;
        boolean isTest = false;
        boolean isDoor = Plat.PlatConfig.DOOR;
        for (SystemConfig config : list) {
            String value = config.ConfigValue;
            if (isDoor) {
                if ("门口屏休眠时间".equals(config.ConfigName)) {
                    time2 = value;
                    isTest = false;
                    break;
                }
            } else {
                if ("床头屏休眠时间".equals(config.ConfigName)) {
                    time2 = value;
                    isTest = false;
                }
                //临时测试休眠对象   床头屏临时测试休眠时间
                if (config.ConfigName.equals("临时测试休眠对象")) {
                    if (!TextUtils.isEmpty(value)) {
                        String[] split = value.split(";");
                        String officeID = split[0];
                        List<String> bedList = Arrays.asList(split[1].split(","));
                        if (Plat.OFFICEID.equals(officeID)) {
                            if (bedList.contains(Plat.BEDNO)) {
                                if (!TextUtils.isEmpty(testScreenOffTime)) {
                                    time2 = testScreenOffTime;
                                    isTest = true;
                                }
                            }
                        }
                    }
                }
            }
        }
        return new Object[]{time2, isTest};
    }

    private void saveDisconnectInfo() {
        String deviceID = AppUtils.getAndroidID();
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏" + AppUtils.getVersionName(this);
        String officeID = Plat.OFFICEID;
        String wardID = Plat.WARDID;
        String bedNo = Plat.BEDNO;

        //当前断网设备的数据
        String logType = "NET";
        String logLevel = "WARN";

        ConnectivityManager connManager = (ConnectivityManager) Plat.app.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        NetworkInfo.DetailedState detailedState = wifiInfo.getDetailedState();
        String logMsg = Plat.PlatConfig.DOOR ? "门口屏wifi断开连接" : "床头屏wifi断开连接" + wifiInfo.toString();
        String disconnectTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date(mCurrentTime != 0 ?
                mCurrentTime
                : System.currentTimeMillis()));
        if (Plat.PlatConfig.DOOR) {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, deviceType, deviceID, logType, logLevel, logMsg,
                    disconnectTime);
        } else {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, bedNo, deviceType, deviceID, logType, logLevel, logMsg,
                    disconnectTime);
        }
        LogFile.saveWifiLog("Wifi State: " + detailedState + "\n NetworkInfo: " + mNetBean.toString());
    }

    private void postDisconnectInfo() {
        if (mNetBean != null) {
            //上次断网的信息还未发送  这里只需要发送上次生成的信息即可
            mNetBean.LOG_MESSAGE += "网络恢复时间：" + TimeUtils.SDF_DATE_3.format(mCurrentTime != 0 ? new Date(mCurrentTime)
                    : new Date(System.currentTimeMillis()));
            Log.e(TAG, "send disconnect info! ");
            Call<RCRespone.LogResponse> call = HttpRestCloudService.getInstance().AddDeviceLogRecord(mNetBean);
            call.enqueue(new Callback<RCRespone.LogResponse>() {
                @Override
                public void onResponse(@NonNull Call<RCRespone.LogResponse> call,
                                       @NonNull Response<RCRespone.LogResponse> response) {
                    mNetBean = null;
                }

                @Override
                public void onFailure(@NonNull Call<RCRespone.LogResponse> call, @NonNull Throwable t) {

                }
            });
        }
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
        Plat.handler.postDelayed(this::initAlertWindowManager, 1000);
    }

    private void initAlertWindowManager() {
        AlertWindowManager.getInstance().init(RootPlat.app, this, findViewById(R.id.alert_list));
    }

    // TODO: 2021/6/21 重启
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        //        ScreenHelper.reboot(this);
        if (Plat.IsContextInit) {
            super.onEvent(event);
            if (!Plat.PlatConfig.DOOR) {
                if (mView == null)
                    mView = new View(getApplicationContext());
                MainActivity.super.onEvent(event);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        DisplayUtils.hideBottomNav(getWindow());
    }


    @Subscribe
    public void onEvent(Event.GreenLampEvent event) {
        if (Plat.PlatConfig.DOOR) {
            if (event.isOpen) {
                openLamp();
            } else {
                closeLamp();
            }
        }
    }

    private void closeLamp() {
        if (Plat.PlatConfig.DOOR_HANDLER != 100) {
            try {
                if (mDoorDeviceManager != null) {
                    int ledControlClose = mDoorDeviceManager.ledControl(Plat.PlatConfig.DOOR_HANDLER, 998);
                    Log.e(TAG, "green lamp Close: " + (ledControlClose == 0));
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    private void openLamp() {
        try {
            if (mDoorDeviceManager == null) {
                ToastUtils.showShort("绑定AIDL服务失败！检测设备是否安装相关服务！");
                return;
            }
            if (Plat.PlatConfig.DOOR_HANDLER == 100) {
                Plat.PlatConfig.DOOR_HANDLER = mDoorDeviceManager.deviceConnect(new ClientCallBack.Stub() {
                    @Override
                    public void onVoltage(int vol) {
                        Log.e(TAG, "onVoltage: ");
                    }
                });
                Log.e(TAG, "连接句柄: " + Plat.PlatConfig.DOOR_HANDLER);
            }
            int ledControlOpen = mDoorDeviceManager.ledControl(Plat.PlatConfig.DOOR_HANDLER, 999);
            Log.e(TAG, "green lamp Open: " + (ledControlOpen == 0));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

}
