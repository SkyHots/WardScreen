package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.RemoteException;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.MotionEvent;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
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
import java.util.Calendar;
import java.util.Date;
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
            if (Plat.PlatConfig.DOOR) {
                if (mDoorDeviceManager != null) {
                    mDoorDeviceManager.deviceDisConnect(Plat.PlatConfig.DOOR_MANAGER_HANDLER);
                }
            } else {
                if (mBedDeviceManager != null) {
                    mBedDeviceManager.deviceDisConnect(mBedDeviceConnect);
                }
            }
            unbindService(mConn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        EventUtils.unregist(this);
        dispose();
        mHandlerReturnHome.removeCallbacksAndMessages(null);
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

        if (Plat.PlatConfig.DOOR) {
            initDoorDeviceManager();
        } else {
            //2020/7/9 床头屏直接推送呼叫
            initBedDeviceManager();
        }
    }

    public static DoorDeviceManager mDoorDeviceManager;
    public static BedDeviceManager mBedDeviceManager;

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

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (mBedDeviceManager != null) {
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
                                int time = P_FindOfficeConfig.FindCallTimeConfig();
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
                                int time = P_FindOfficeConfig.FindCallTimeConfig();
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
                                } else {
                                    Log.e(TAG, "呼叫按钮点击太频繁");
                                }

                            }
                        });
                    }
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        }, 5000);

    }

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
                Log.e(TAG, "checkNet: true");
                postDisconnectInfo();
                mDisconnectCount = 0;
                //更新息屏时间
                try {
                    RCRespone.ServerTime body = response.body();
                    mCurrentTime = body.DATA.ServerTime * 1000;
                    String time2 = body.DATA.DormancyConfig;
                    if (time2 != null && mCurrentTime != 0) {
                        Log.e(TAG, "息屏时间段: " + time2);
                        String current = TimeUtils.SDF_HOUR_MINITES.format(mCurrentTime);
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
                                    Settings.System.SCREEN_OFF_TIMEOUT, 3 * 60 * 1000);
                        } else {
                            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                            @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                                    pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                                            TAG);
                            mWakeLock.acquire(1000);
                            mWakeLock.release();
                            Settings.System.putInt(getContentResolver(),
                                    Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "onResponse: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(@NonNull Call<RCRespone.ServerTime> call, @NonNull Throwable t) {
                Log.e(TAG, "checkNet: false");
                mDisconnectCount++;
                if (mDisconnectCount == 3) {
                    mDisconnectCount = 0;
                    WifiHelper.resetWifi();
                    saveDisconnectInfo();
                }
            }
        });
    }

    private void saveDisconnectInfo() {
        String deviceID = AppUtils.getMacAddress();
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏";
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
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date(mCurrentTime != 0 ? mCurrentTime
                : System.currentTimeMillis()));
        if (Plat.PlatConfig.DOOR) {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, deviceType, deviceID, logType, logLevel, logMsg, time);
        } else {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, bedNo, deviceType, deviceID, logType, logLevel, logMsg,
                    time);
        }
        LogFile.saveWifiLog("Wifi State: " + detailedState + "\n NetworkInfo: " + mNetBean.toString());
    }

    private void postDisconnectInfo() {
        if (mNetBean != null) {
            //上次断网的信息还未发送  这里只需要发送上次生成的信息即可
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        if (Plat.IsContextInit) {
            super.onEvent(event);
            if (!Plat.PlatConfig.DOOR) {
                MainActivity.super.onEvent(event);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.System.canWrite(this)) {
                Settings.System.putInt(getContentResolver(),
                        Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
            }
        } else {
            Settings.System.putInt(getContentResolver(),
                    Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        }
    }

    public static boolean belongCalendar(Date nowTime, Date beginTime, Date endTime) {
        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);
        Calendar begin = Calendar.getInstance();
        begin.setTime(beginTime);
        Calendar end = Calendar.getInstance();
        end.setTime(endTime);
        //配置时段类似于  beginTime：07：00   endTime：00：30  时结束时段天数加一天
        if (endTime.getHours() < beginTime.getHours()) {
            end.add(Calendar.DATE, 1);
        } else if (endTime.getHours() == beginTime.getHours()) {
            if (endTime.getMinutes() < beginTime.getMinutes()) {
                end.add(Calendar.DATE, 1);
            }
        }
        return date.after(begin) && date.before(end);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Subscribe
    public void onEvent(Event.GreenLampEvent event) {
        if (event.isOpen) {
            openLamp();
        } else {
            closeLamp();
        }
    }

    @Subscribe
    public void onEvent(Event.HungUpEvent event) {
        try {
            mBedDeviceManager.callStop(mBedDeviceConnect);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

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

    private void openLamp() {
        try {
            if (mDoorDeviceManager == null) {
                ToastUtils.showShort("绑定AIDL服务失败！检测设备是否安装相关服务！");
                return;
            }
            if (Plat.PlatConfig.DOOR_MANAGER_HANDLER == 100) {
                Plat.PlatConfig.DOOR_MANAGER_HANDLER = mDoorDeviceManager.deviceConnect(new ClientCallBack.Stub() {
                    @Override
                    public void onVoltage(int vol) {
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
