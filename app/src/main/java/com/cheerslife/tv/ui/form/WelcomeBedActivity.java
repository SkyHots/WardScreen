package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.provider.Settings;
import android.support.annotation.IdRes;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.RequiresApi;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.application.RegisterWelcomeActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_PatientInfo;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.service.CrashLogService;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.tv.ui.view.MyTextWatcher;
import com.cheerslife.tv.ui.view.SelectOfficeView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.gson.Gson;

import org.greenrobot.eventbus.Subscribe;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import retrofit2.Call;
import retrofit2.Response;


public class WelcomeBedActivity extends RegisterWelcomeActivity {

    private static final String TAG = "WelcomeBedActivity";
    private SelectOfficeView mSelectOfficeView;
    private Handler mHandler = new Handler();
    private Timer mTimer;

    class WelRunnable implements Runnable {
        private String[] input;

        public void setInput(String[] input) {
            this.input = input;
        }

        private List<P_Hospital> hospitals = Lists.newArrayList();

        public List<P_Hospital> getHospitalView() {
            return hospitals;
        }

        public String officeNmae;
        public String officeID;
        public String wardID;
        public String wardName;
        public String bedNo;
        public String hisbedNo;
        public String inhosID;
        public int inHosTimes;

        @Override
        public void run() {
            HttpRestCloudService.getInstance().FindOfficeNames().enqueue(new retrofit2.Callback<RCRespone.OfficeNamesInfoRes>() {
                @Override
                public void onResponse(Call<RCRespone.OfficeNamesInfoRes> call, Response<RCRespone.OfficeNamesInfoRes> response) {
                    Throwable throwable = new Throwable("未找到病区");
                    if (response.body() == null) {
                        onFailure(null, throwable);
                        return;
                    }
                    List<P_Hospital> p_hospitals = response.body().DATA;
                    if (p_hospitals == null || p_hospitals.size() == 0) {
                        onFailure(null, throwable);
                        return;
                    }
                    hospitals.clear();
                    hospitals.addAll(p_hospitals);
                    mSelectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
                            hospitals, v1 -> {
                        ViewGroup viewGroup = (ViewGroup) v1.getParent();
                        int index = viewGroup.indexOfChild(v1);
                        for (int i = 0; i < viewGroup.getChildCount(); i++) {
                            if (i != index)
                                viewGroup.getChildAt(i).setEnabled(true);
                        }
                        v1.setEnabled(false);
                        officeNmae = ((TextView) v1).getText().toString();
                        officeID = (String) v1.getTag();
                        ((TextView) findViewById(R.id.register_office_input)).setText(officeNmae);
                        ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                        ((TextView) findViewById(R.id.register_bed_input)).setText("请选择病床号");
                        dismiss();
                    });
                    showPopWindow(R.id.register_office_input_layout, mSelectOfficeView);
                }

                @Override
                public void onFailure(Call<RCRespone.OfficeNamesInfoRes> call, Throwable t) {
                    ToastUtils.showShort(t.getMessage());
                }
            });
        }
    }

    private Handler mHandlePop = new Handler();

    private void dismiss() {
        mHandlePop.removeCallbacksAndMessages(null);
        mHandlePop.postDelayed(() -> {
            if (mSelectOfficeView != null)
                mSelectOfficeView.dismiss();
        }, 250);
    }

    private void showPopWindow(@IdRes int layoutId, SelectOfficeView selectOfficeView) {
        selectOfficeView.setFocusable(false);
        selectOfficeView.setOutsideTouchable(true);
        selectOfficeView.setTouchable(true);
        selectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
        View view = findViewById(layoutId);
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        selectOfficeView.showAtLocation(view, Gravity.NO_GRAVITY, location[0], location[1] + view.getMeasuredHeight());
    }

    @Override
    public void onBackPressed() {
        if (mSelectOfficeView != null && mSelectOfficeView.isShowing())
            mSelectOfficeView.dismiss();
        else
            super.onBackPressed();
    }

    @Override
    protected int getRegisterContentView() {
        return R.layout.welcome_register;
    }

    @Override
    protected int getWelcomeContentView() {
        return R.layout.welcome_layout;
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void initRegister() {
        ViewStub viewStub = findViewById(R.id.welcome_register_viewstub);
        if (viewStub != null)
            viewStub.inflate();
        final String[] input = new String[2];
        WelRunnable welRunnable = new WelRunnable();
        ((EditText) findViewById(R.id.register_ip_input)).setText(Plat.DEFAULT_HOST);
        ((EditText) findViewById(R.id.register_port_input)).setText(String.valueOf(Plat.DEFAULT_PORT));
        input[0] = Plat.DEFAULT_HOST;
        input[1] = String.valueOf(Plat.DEFAULT_PORT);
        welRunnable.setInput(input);
        String versionName = AppUtils.getVersionName(this);
        ((TextView) findViewById(R.id.versionName)).setText(getString(R.string.app_version_name) + versionName);

        //服务器ip修改
        ((EditText) findViewById(R.id.register_ip_input)).addTextChangedListener(new MyTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                welRunnable.getHospitalView().clear();
                welRunnable.officeID = "";
                welRunnable.officeNmae = "";
                welRunnable.wardID = "";
                welRunnable.wardName = "";
                ((TextView) findViewById(R.id.register_office_input)).setText("请选择病区");
                ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                ((TextView) findViewById(R.id.register_bed_input)).setText("请选择床号");
                input[0] = s.toString();
                mHandler.removeCallbacksAndMessages(null);
            }
        });
        //服务器端口修改
        ((EditText) findViewById(R.id.register_port_input)).addTextChangedListener(new MyTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                welRunnable.getHospitalView().clear();
                welRunnable.officeID = "";
                welRunnable.officeNmae = "";
                welRunnable.wardID = "";
                welRunnable.wardName = "";
                ((TextView) findViewById(R.id.register_office_input)).setText("请选择病区");
                ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                ((TextView) findViewById(R.id.register_bed_input)).setText("请选择床号");
                input[1] = s.toString();
                mHandler.removeCallbacks(welRunnable);
            }
        });
        //病区选择
        findViewById(R.id.register_office_input).setOnClickListener(view -> {
            if (ButtonUtils.isButtonLock(1000))
                return;
            mHandler.removeCallbacksAndMessages(null);
            RestfulService.getInstance().setDefaultHost(String.format("http://%s:%s", welRunnable.input[0],
                    welRunnable.input[1]));
            HttpRestCloudService.changeRestfulApi();
            mHandler.post(welRunnable);
        });

        //病房选择
        findViewById(R.id.register_ward_input).setOnClickListener(view -> {
            if (ButtonUtils.isButtonLock(1000))
                return;
            if ("请选择病区".equals(((TextView) findViewById(R.id.register_office_input)).getText().toString())) {
                ToastUtils.showShort("请选择病区");
                return;
            }
            if (!TextUtils.isEmpty(welRunnable.officeID)) {
                HttpRestCloudService.FindWardNames(welRunnable.officeID, new Callback<List<P_Ward>>() {
                    @Override
                    public void onSuccess(List<P_Ward> p_wards) {
                        if (p_wards == null || p_wards.size() == 0) {
                            onFailure(new Throwable("该病区无病房"));
                            return;
                        }
                        List<P_Hospital> p_hospitals = Lists.newArrayList();
                        for (P_Ward ward : p_wards) {
                            P_Hospital p_hospital = new P_Hospital();
                            p_hospital.setOfficeID(ward.getWardID());
                            p_hospital.setOfficeName(ward.getWardName());
                            p_hospitals.add(p_hospital);
                        }
                        mSelectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
                                p_hospitals, v1 -> {
                            ViewGroup viewGroup = (ViewGroup) v1.getParent();
                            int index = viewGroup.indexOfChild(v1);
                            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                                if (i != index)
                                    viewGroup.getChildAt(i).setEnabled(true);
                            }
                            v1.setEnabled(false);
                            welRunnable.wardName = ((TextView) v1).getText().toString();
                            welRunnable.wardID = (String) v1.getTag();
                            ((TextView) findViewById(R.id.register_ward_input)).setText(((TextView) v1).getText().toString());
                            ((TextView) findViewById(R.id.register_bed_input)).setText("请选择病床号");
                            dismiss();
                        });
                        showPopWindow(R.id.register_ward_input_layout, mSelectOfficeView);
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        ToastUtils.showShort(t.getMessage());
                    }
                });
            }
        });

        //病床选择
        findViewById(R.id.register_bed_input).setOnClickListener(v -> {
            if (ButtonUtils.isButtonLock(1000))
                return;
            if ("请选择病房号".equals(((TextView) findViewById(R.id.register_ward_input)).getText().toString())) {
                ToastUtils.showShort("请选择病房号");
                return;
            }
            if (!TextUtils.isEmpty(welRunnable.officeID) && !TextUtils.isEmpty(welRunnable.wardID)) {
                Call<RCRespone.DoorWayBedNoListInfoRes> call =
                        HttpRestCloudService.getInstance().FindDoorwayScreenBedNoList(welRunnable.officeID,
                                welRunnable.wardID);
                call.enqueue(new retrofit2.Callback<RCRespone.DoorWayBedNoListInfoRes>() {
                    @Override
                    public void onResponse(Call<RCRespone.DoorWayBedNoListInfoRes> call,
                                           Response<RCRespone.DoorWayBedNoListInfoRes> response) {
                        RCRespone.DoorWayBedNoListInfoRes bedNoListInfoRes = response.body();
                        List<P_DoorBed> doorBeds = null;
                        if (bedNoListInfoRes != null) {
                            doorBeds = bedNoListInfoRes.DATA;
                        }
                        if (doorBeds == null || doorBeds.size() == 0) {
                            ToastUtils.showShort("该病房没有病床");
                            return;
                        }

                        List<P_Hospital> p_hospitals = Lists.newArrayList();
                        for (P_DoorBed doorBed : doorBeds) {
                            P_Hospital p_hospital = new P_Hospital();
                            String inHosId = "00";
                            int inHosTimes = 0;
                            if (doorBed.getPatientInfo() != null) {
                                inHosId = doorBed.getPatientInfo().getInHosID();
                                inHosTimes = doorBed.getPatientInfo().getInHosTimes();
                            }
                            p_hospital.setOfficeID(doorBed.getHisBedNO() + "_" + inHosId + "_" + inHosTimes);
                            p_hospital.setOfficeName(doorBed.getBedNO());
                            p_hospitals.add(p_hospital);
                        }
                        mSelectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
                                p_hospitals, v1 -> {
                            ViewGroup viewGroup = (ViewGroup) v1.getParent();
                            int index = viewGroup.indexOfChild(v1);
                            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                                if (i != index)
                                    viewGroup.getChildAt(i).setEnabled(true);
                            }
                            v1.setEnabled(false);
                            welRunnable.bedNo = ((TextView) v1).getText().toString();
                            String[] strings = ((String) v1.getTag()).split("_");
                            welRunnable.hisbedNo = strings[0];
                            welRunnable.inhosID = strings[1];
                            welRunnable.inHosTimes = Integer.parseInt(strings[2]);
                            ((TextView) findViewById(R.id.register_bed_input)).setText(((TextView) v1).getText().toString());
                            dismiss();
                        });
                        showPopWindow(R.id.register_bed_input_layout, mSelectOfficeView);
                    }

                    @Override
                    public void onFailure(Call<RCRespone.DoorWayBedNoListInfoRes> call, Throwable t) {
                        ToastUtils.showShort(t.getMessage());
                    }
                });
            }
        });

        //登录按钮
        findViewById(R.id.layout_login).setOnClickListener(view -> {
            if ("请选择病区".equals(((TextView) findViewById(R.id.register_office_input)).getText().toString())) {
                ToastUtils.showShort("请选择病区");
            } else if ("请选择病房号".equals(((TextView) findViewById(R.id.register_ward_input)).getText().toString())) {
                ToastUtils.showShort("请选择病房号");
            } else if ("请选择病床号".equals(((TextView) findViewById(R.id.register_bed_input)).getText().toString())) {
                ToastUtils.showShort("请选择病床号");
            } else {
                if (ButtonUtils.isButtonLock(1500)) {
                    ToastUtils.show("登录中，请稍候...", Toast.LENGTH_LONG);
                } else {
                    Manage.requestAndSave(welRunnable.officeID, welRunnable.hisbedNo, new Callback<P_DoorBed>() {
                        @Override
                        public void onSuccess(P_DoorBed bed) {
                            try {
                                BaseApplication.initRabbit();
                                Manage.refreshConfig(input[0], input[1], welRunnable.officeID,
                                        welRunnable.officeNmae, welRunnable.wardID, welRunnable.wardName, welRunnable.bedNo,
                                        welRunnable.hisbedNo, welRunnable.inhosID, String.valueOf(welRunnable.inHosTimes));
                                MMKVUtils.writeP_DoorBed(new Gson().toJson(bed));
                            } catch (IOException ignored) {
                            }
                            P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
                            if (doorBed != null) {
                                HttpRestCloudService.HTTP_REQUEST_TIMES = Integer.MIN_VALUE;
                                HttpRestCloudService.ModelHttp.refresh();
                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            ToastUtils.showLong("服务返回失败");
                        }
                    });
                }
            }
        });
        //退出
        findViewById(R.id.layout_exit).setOnClickListener(view -> {
            WelcomeBedActivity.this.finish();
            System.exit(0);
        });
    }

    @Override
    protected void initFinish() {
        findViewById(R.id.finish_bed).setVisibility(View.VISIBLE);
        findViewById(R.id.finish_bed).setOnClickListener(v -> {
            finish();
            System.exit(0);
        });
    }

    private Handler mReLoginHandler = new Handler();
    private boolean mCanLogin = true;

    private void dispatchLoginActivity() {
        mCanLogin = false;
        mReLoginHandler.removeCallbacksAndMessages(null);
        mReLoginHandler.postDelayed(() -> mCanLogin = true, 60000);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.welcome_layout_bed);
        initFinish();
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiManager.setWifiEnabled(true);
        DisplayUtils.hideBottomNav(getWindow());

        Plat.init(getApplication());
        mTimer = new Timer();
        mTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                checkNet();
            }
        }, 60 * 1000, 60 * 1000);
        mTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (mCanLogin && mIsResume) {
                    autoLogin();
                }
            }
        }, 30 * 1000, 30 * 1000);
    }

    private boolean mIsResume;
    private int mDisconnectCount;

    private void checkNet() {
        if (mIsResume)
            HttpRestCloudService.getInstance().GetServerTime().enqueue(new retrofit2.Callback<RCRespone.ServerTime>() {
                @Override
                public void onResponse(@NonNull Call<RCRespone.ServerTime> call,
                                       @NonNull Response<RCRespone.ServerTime> response) {
                    if (response.isSuccessful())
                        mDisconnectCount = 0;
                    else
                        onFailure(call, new Throwable("fail"));
                }

                @Override
                public void onFailure(@NonNull Call<RCRespone.ServerTime> call, @NonNull Throwable t) {
                    mDisconnectCount++;
                    if (mDisconnectCount == 3) {
                        mDisconnectCount = 0;
                        WifiHelper.resetWifi();
                    }
                }
            });
    }

    @Subscribe()
    public void onEvent(Event.AppInitEvent event) {
        VLog.i(Plat.PlatConfig.INIT_TAG, "WelcomeActivity Event.AppInitEvent complete ,and start ready login");
        if (Manage.isAutoLogin()) {
            autoLogin();
        } else {
            initRegister();
        }
    }

    private void autoLogin() {
        ControlManager.getConfigServe(new ControlManager.CallBackConfigInterface() {
            @Override
            public void onSuccess(@NonNull RCRequest.ScreenConfig c) {
                Log.e(TAG, "远程获取配置信息成功");
                if (!c.isBedConfigRight()) {
                    onFail(new Throwable("配置信息不完善"));
                } else {
                    Manage.requestAndSave(c.OFFICE_ID, c.BED_NO, new Callback<P_DoorBed>() {
                        @Override
                        public void onSuccess(P_DoorBed bed) {
                            try {
                                P_PatientInfo patientInfo = bed.getPatientInfo();
                                Manage.refreshConfig(c.SERVER_IP, c.SERVER_PORT, c.OFFICE_ID,
                                        c.OFFICE_NAME, c.WARD_ID, c.WARD_NAME, c.BED_NO, c.BED_NO, patientInfo == null ? "" :
                                                patientInfo.getInHosID(), patientInfo == null ? "" :
                                                String.valueOf(patientInfo.getInHosTimes()));
                                MMKVUtils.writeP_DoorBed(new Gson().toJson(bed));
                                BaseApplication.initRabbit();
                            } catch (IOException ignored) {
                            }
                            P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
                            if (doorBed != null) {
                                HttpRestCloudService.HTTP_REQUEST_TIMES = Integer.MIN_VALUE;
                                HttpRestCloudService.ModelHttp.refresh();
                            }
                        }

                        @Override
                        public void onFailure(Throwable t) {
                            ToastUtils.showLong("服务返回失败");
                        }
                    });
                }
            }

            @Override
            public void onFail(Throwable throwable) {
                Log.e(TAG, "远程获取配置信息失败," + throwable.getMessage());
                BaseApplication.initRabbit();
                HttpRestCloudService.HTTP_REQUEST_TIMES = Integer.MIN_VALUE;
                HttpRestCloudService.ModelHttp.refresh();
            }
        });
    }

    @Subscribe()
    public void onEvent(Event.AppHttpDataInitErrorEvent event) {
        if (event.isSuccess) {
            WifiHelper.postAppVersion();
            ControlManager.changeConfig("BedsideScreen", new ControlManager.ChangeClientConfigInterface() {
                @Override
                public void onSuccess(String msg) {
                    ToastUtils.showShort("保存配置成功," + msg);
                }

                @Override
                public void onFail(Throwable throwable) {
                    ToastUtils.showShort("保存配置失败，" + throwable.getMessage());
                }
            });
            endViewCover(MainActivity.class);
        } else {
            initRegister();
            ToastUtils.showShort("获取服务失败，请检查网络");
        }
    }

    // 用户权限申请的回调方法
    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == BaseActivity.permissionsRequestCode) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (grantResults.length > 0) {
                    for (int i = 0; i < grantResults.length; i++) {
                        int grantResult = grantResults[i];
                        switch (grantResult) {
                            case PackageManager.PERMISSION_GRANTED://同意授权0
                                Plat.ISPERMISSION = true;
                                break;
                            case PackageManager.PERMISSION_DENIED://拒绝授权-1
                                ToastUtils.showShort(permissions[i] + "权限获取失败,系统即将关闭");
                                finish();
                                break;
                        }
                    }
                }
            }
        }
        if (requestCode == BaseActivity.action_manage_overlay_permission) {
            if (!Settings.canDrawOverlays(this)) {
                ToastUtils.showShort("申请系统弹框失败，呼叫等功能无法使用");
            }
        }
    }

    @Override
    public void endViewCover(Class clazz) {
        startActivityForResult(new Intent(this, clazz), REQUEST_MAINACTIVITY);
    }

    private static final int REQUEST_MAINACTIVITY = 1002;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        mCanLogin = false;
        if (resultCode == RESULT_CANCELED && requestCode == REQUEST_MAINACTIVITY) {
            ViewStub viewStub = findViewById(R.id.welcome_register_viewstub);
            if (viewStub != null && viewStub.getParent() != null) {
                initRegister();
            }
        }
    }

    //亮屏
    private void screenOn(String text) {
        String time = getTime();
        FileUtils.writeFile(CrashLogService.PATH + File.separator + "screen_on_" + time + ".txt", text);
        PowerManager pm = (PowerManager) Plat.app.getSystemService(Context.POWER_SERVICE);
        @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                        TAG);
        mWakeLock.acquire(1000);
        Settings.System.putInt(Plat.app.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        initRegister();
    }

    private String getTime() {
        return new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.CHINA)
                .format(new Date(Plat.SERVER_TIME == 0 ? System.currentTimeMillis() : Plat.SERVER_TIME));
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        screenOn(getTime() + "\n onRestoreInstanceState方法执行了");
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            if (DisplayUtils.isSoftShowing(getWindow())) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(getWindow().getDecorView().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
        dispatchLoginActivity();
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onResume() {
        mIsResume = true;
        super.onResume();
    }

    @Override
    protected void onPause() {
        mIsResume = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (mTimer != null)
            mTimer.cancel();
        super.onDestroy();
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventUtils.regist(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventUtils.unregist(this);
    }
}
