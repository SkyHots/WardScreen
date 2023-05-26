package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.support.annotation.NonNull;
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
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.tv.utils.ShellUtils;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.DeviceIdUtil;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.softwinner.ApiRequest;
import com.softwinner.CallManager;
import com.softwinner.Gpio;
import com.softwinner.LinePhoneService;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;
import org.linphone.core.Core;
import org.linphone.core.CoreListenerStub;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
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

    private static final boolean IS_YOIO = true;
    private static final String TAG = "MainActivity";
    View mView;
    private Handler mHandlerReturnHome;
    private Handler mHandlerScreenOff;
    private long mLastCallUpTime;
    private long mLastHungUpTime;

    private RCRequest.PostWifiBean mNetBean;
    private long mCurrentTime;

    private static final String FORM_KEY = "MainForm";
    private Disposable mDisposable;

    private int mDisconnectCount;
    private static String sParentSipNumber;//呼叫主机的账号

    @Override
    protected void onDestroy() {
        screenOn();
        EventUtils.unregist(this);
        dispose();
        mHandlerReturnHome.removeCallbacksAndMessages(null);
        mHandlerScreenOff.removeCallbacksAndMessages(null);
        Settings.System.putInt(getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        super.onDestroy();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        screenOn();
        mHandlerReturnHome.removeCallbacksAndMessages(null);
        mHandlerScreenOff.removeCallbacksAndMessages(null);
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
        if (Plat.PlatConfig.DOOR && IS_YOIO) {
            Gpio.setMulSel(Gpio3Grou, Gpio3Num, 1);
            Gpio.writeGpio(Gpio3Grou, Gpio3Num, 0);
        } else {
            startYLServer();
        }

        mHandlerReturnHome = new Handler();
        mHandlerScreenOff = new Handler();
        dispose();
        mDisposable = Observable.interval(0, 60, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> checkNet(),
                        throwable -> Log.e(TAG, "accept: 轮询获取网络状态异常"));
    }

    private void bedPublishCallUpMq() {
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

        String routingKey = "CallEvent." + Plat.OFFICEID + "." + Plat.WARDID + ".#";
        RabbitMQManager.getInstance().publish(entity, routingKey);
    }

    private static boolean isCallFlag;

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int scanCode = event.getScanCode();
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            if (!Plat.PlatConfig.DOOR) {
                if (isCallFlag && scanCode == 11) {//在呼叫 面板上的取消
                    handleHungUpNow();
                    return true;
                }
            }
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (!Plat.PlatConfig.DOOR) {
                if (!isCallFlag) {//没有呼叫
                    if ((scanCode == 2 || scanCode == 3) && !isConnected) {//手柄或者面板呼叫
                        handleCallUp();
                        return true;
                    }
                } else {//在呼叫
                    if (scanCode == 2) {//手柄取消
                        handleHungUp();
                        return true;
                    }
                }
            }
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_BACK) {
            return false;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void handleCallUp() {
        long timeMillis = System.currentTimeMillis();
        if (timeMillis - mLastHungUpTime > 2000) {
            mLastCallUpTime = timeMillis;
            isCallFlag = true;
            callNum();
            bedPublishCallUpMq();
            screenOn();
        }
    }

    private void handleHungUpNow() {
        handUp();
        bedPublishHungUpMq();
    }

    private void handleHungUp() {
        long timeMillis = System.currentTimeMillis();
        if (timeMillis - mLastCallUpTime > 20000) {
            mLastHungUpTime = timeMillis;
            handUp();
            bedPublishHungUpMq();
        }
    }

    private void screenOn() {
        if (!Plat.PlatConfig.DOOR) {
            ShellUtils.execAutoRoot("echo 130 > /sys/class/gpio_sw/PD21/data");
        }
    }

    private void screenOff() {
        if (!Plat.PlatConfig.DOOR) {
            mHandlerScreenOff.postDelayed(() -> {
                ShellUtils.execAutoRoot("echo 140 > /sys/class/gpio_sw/PD21/data");
            }, 3 * 60 * 1000);
        }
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
                    String time2 = body.DATA.DormancyConfig;
                    if (time2 != null && mCurrentTime != 0) {
                        String current = TimeUtils.SDF_HOUR_MINITES.format(mCurrentTime);
                        String begin = time2.substring(0, 5);
                        String end = time2.substring(6);
                        boolean flag = belongCalendar(current, begin, end);
                        if (flag && !Plat.PlatConfig.DOOR) {
                            screenOff();
                        } else {
                            screenOn();
                        }
                    }
                } catch (Exception ignored) {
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

    private void saveDisconnectInfo() {
        String deviceID = AppUtils.getMacAddress();
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏" + AppUtils.getVersionName(this);
        String officeID = Plat.OFFICEID;
        String wardID = Plat.WARDID;
        String bedNo = Plat.BEDNO;

        //当前断网设备的数据
        String logType = "NET";
        String logLevel = "WARN";

        ConnectivityManager connManager = (ConnectivityManager) Plat.app.getSystemService(Context.CONNECTIVITY_SERVICE);
        @SuppressLint("MissingPermission") NetworkInfo wifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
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
            mNetBean.LOG_MESSAGE += "网络恢复时间：" + TimeUtils.SDF_DATE_3.format(mCurrentTime != 0 ? mCurrentTime
                    : System.currentTimeMillis());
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
                if (mView == null)
                    mView = new View(getApplicationContext());
                MainActivity.super.onEvent(event);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        screenOn();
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

    public static boolean belongCalendar(String nowTime, String beginTime, String endTime) {
        int set = Integer.parseInt(nowTime.replaceAll(":", ""));
        int begin = Integer.parseInt(beginTime.replaceAll(":", ""));
        int end = Integer.parseInt(endTime.replaceAll(":", ""));
        if (begin > end) {
            return set < end || set > begin;
        } else {
            return set > begin && set < end;
        }
    }

    @Subscribe
    public void onEvent(Event.GreenLampEvent event) {
        controlLamp(event.isOpen);
    }

    char Gpio3Grou = 'D';
    int Gpio3Num = 21;//IO2

    private void controlLamp(boolean isOpen) {
        if (Plat.PlatConfig.DOOR && IS_YOIO) {
            Gpio.writeGpio(Gpio3Grou, Gpio3Num, isOpen ? 1 : 0);
        }
    }

    private void startYLServer() {
        myHandler = new MyHandler(MainActivity.this);
        startService(new Intent(this, LinePhoneService.class));
    }

    private static MyHandler myHandler;

    public void handUp() {
        CallManager.getInstance().handUp();
    }

    @Subscribe
    public void onEvent(Event.HungUpEvent event) {
        handUp();
    }

    public void callNum() {
        if (sParentSipNumber != null) {
            CallManager.getInstance().callPhone(sParentSipNumber);
        } else {
            Log.e(TAG, "sParentSipNumber = null");
        }
    }

    public static Handler getMyHandle() {
        return myHandler;
    }

    private static boolean isConnected;//通话中

    private static class MyHandler extends Handler {
        private final WeakReference<MainActivity> mAct;
        private AudioManager mAm;

        public MyHandler(MainActivity mainActivity) {
            mAct = new WeakReference<>(mainActivity);
        }

        @Override
        public void handleMessage(Message msg) {
            MainActivity mainAct = mAct.get();
            if (mAm == null)
                mAm = (AudioManager) mainAct.getSystemService(Context.AUDIO_SERVICE);
            if (mainAct != null) {
                switch (msg.what) {
                    case 1://收到来电...
                        mAm.requestAudioFocus(null, AudioManager.STREAM_RING, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE);
                        mAm.setMode(AudioManager.MODE_RINGTONE);
                        CallManager.getInstance().acceptCall();
                        break;
                    case 2://呼叫中...
                        if (mAm.getMode() != AudioManager.MODE_IN_COMMUNICATION) {
                            mAm.setMode(AudioManager.MODE_IN_COMMUNICATION);
                        }
                        mAm.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE);
                        break;
                    case 7://来电通话中...
                        isConnected = true;
                        if (mAm.getMode() != AudioManager.MODE_IN_COMMUNICATION) {
                            mAm.setMode(AudioManager.MODE_IN_COMMUNICATION);
                        }
                        mAm.requestAudioFocus(null, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE);
                        break;
                    case 8://去电通话中...
                        isConnected = true;
                        break;
                    case 13://通话结束...
                        mAm.abandonAudioFocus(null);
                        mAm.setMode(AudioManager.MODE_NORMAL);
                        bedPublishHungUpMq();
                        break;
                    case 102://sip注册成功...
                        Core core = LinePhoneService.getCore();
                        if (core != null)
                            core.addListener(new CoreListenerStub() {
                                @Override
                                public void onCallStateChanged(Core core, org.linphone.core.Call call,
                                                               org.linphone.core.Call.State state, String
                                                                       message) {
                                    int stateInt = 0;
                                    if (state == org.linphone.core.Call.State.IncomingReceived) {
                                        stateInt = 1;
                                    } else if (state == org.linphone.core.Call.State.OutgoingInit) {
                                        stateInt = 2;
                                    } else if (state == org.linphone.core.Call.State.StreamsRunning) {
                                        stateInt = 7;
                                    } else if (state == org.linphone.core.Call.State.Pausing) {
                                        stateInt = 8;
                                    } else if (state == org.linphone.core.Call.State.Released) {
                                        stateInt = 13;
                                    }
                                    if (stateInt > 0) {
                                        Message msg = myHandler.obtainMessage();
                                        msg.obj = call.getRemoteAddress().getUsername();
                                        msg.what = stateInt;
                                        myHandler.sendMessage(msg);
                                    }
                                }
                            });
                        break;
                    case -3://注册sip通话
                        registerSipCall();
                        break;
                }
            }
        }
    }

    public static void bedPublishHungUpMq() {
        isCallFlag = false;
        isConnected = false;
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
        String routingKey = "CallEvent." + Plat.OFFICEID + "." + Plat.WARDID + ".#";
        RabbitMQManager.getInstance().publish(entity, routingKey);
    }

    private static void registerSipCall() {
        Map<String, Object> param = new HashMap<>();
        param.put("deviceCode", DeviceIdUtil.getSERIAL());
        ApiRequest.get("nurse.station.getDiviceSipNumber", param, data -> {
            try {
                JSONObject obj = new JSONObject(data);
                String code = obj.getString("code");
                if ("200".equals(code)) {
                    JSONObject result = obj.getJSONObject("result");
                    String sipNumber = result.getString("sipNumber");
                    String sipPassword = result.getString("sipPassword");
                    String gateway = result.getString("gateway");
                    sParentSipNumber = result.getString("parentSipNumber");
                    CallManager.getInstance().registerUser(gateway, sipNumber, sipPassword);
                } else {
                    ToastUtils.showShort("获取sip注册信息失败，code=" + code);
                }
            } catch (Exception e) {
                ToastUtils.showShort(e.getMessage());
            }
        });
    }
}
