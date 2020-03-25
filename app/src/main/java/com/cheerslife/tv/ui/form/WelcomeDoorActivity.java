package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.tv.ui.view.SelectOfficeView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import retrofit2.Call;
import retrofit2.Response;


public class WelcomeDoorActivity extends RegisterWelcomeActivity {

    private static final String TAG = "WelcomeDoorActivity";

    private SelectOfficeView mSelectOfficeView;
    private Handler mHandler = new Handler();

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

        @Override
        public void run() {
            HttpRestCloudService.getInstance().FindOfficeNames().enqueue(new retrofit2.Callback<RCRespone.OfficeNamesInfoRes>() {
                @Override
                public void onResponse(Call<RCRespone.OfficeNamesInfoRes> call, Response<RCRespone.OfficeNamesInfoRes> response) {
                    if (response.body()==null){
                        onFailure(null, new Throwable("未找到病区"));
                        return;
                    }
                    List<P_Hospital> p_hospitals = response.body().DATA;
                    if (p_hospitals == null || p_hospitals.size() == 0) {
                        onFailure(null, new Throwable("未找到病区"));
                        return;
                    }
                    hospitals.clear();
                    hospitals.addAll(p_hospitals);
                    mSelectOfficeView = new SelectOfficeView(WelcomeDoorActivity.this,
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
                        dismiss();
                    });
                    mSelectOfficeView.setFocusable(true);
                    mSelectOfficeView.setTouchable(true);
                    mSelectOfficeView.setOutsideTouchable(true);
                    mSelectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
                    //                    selectOfficeView.showAsDropDown(findViewById(R.id.register_office_input_layout));

                    View view = findViewById(R.id.register_office_input_layout);
                    int[] location = new int[2];
                    view.getLocationOnScreen(location);
                    mSelectOfficeView.showAtLocation(view, Gravity.NO_GRAVITY, location[0],
                            location[1] + view.getMeasuredHeight());
                }

                @Override
                public void onFailure(Call<RCRespone.OfficeNamesInfoRes> call, Throwable t) {
                    ToastUtils.showShort(t.getMessage());
                }
            });
        }
    }

    @Override
    protected int getRegisterContentView() {
        return R.layout.welcome_register;
    }

    @Override
    protected int getWelcomeContentView() {
        return R.layout.welcome_layout;
    }

    @Override
    protected void initRegister() {
        ViewStub viewStub = findViewById(R.id.welcome_register_viewstub);
        if (viewStub != null)
            viewStub.inflate();
        final String[] input = new String[2];
        final WelRunnable welRunnable = new WelRunnable();
        ((EditText) findViewById(R.id.register_ip_input)).setText(Plat.DEFAULT_HOST);
        ((EditText) findViewById(R.id.register_port_input)).setText(String.valueOf(Plat.DEFAULT_PORT));
        input[0] = Plat.DEFAULT_HOST;
        input[1] = String.valueOf(Plat.DEFAULT_PORT);
        welRunnable.setInput(input);

        //服务器修改
        ((EditText) findViewById(R.id.register_ip_input)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                welRunnable.getHospitalView().clear();
                welRunnable.officeID = "";
                welRunnable.officeNmae = "";
                ((TextView) findViewById(R.id.register_office_input)).setText("请选择病区");
                ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                input[0] = s.toString();
                mHandler.removeCallbacksAndMessages(null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        //服务器端口修改
        ((EditText) findViewById(R.id.register_port_input)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                welRunnable.getHospitalView().clear();
                welRunnable.officeID = "";
                welRunnable.officeNmae = "";
                ((TextView) findViewById(R.id.register_office_input)).setText("请选择病区");
                ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                input[1] = s.toString();
                mHandler.removeCallbacksAndMessages(null);
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        //病区
        findViewById(R.id.register_office_input).setOnClickListener(view -> {
            mHandler.removeCallbacksAndMessages(null);
            RestfulService.getInstance().setDefaultHost(
                    String.format("http://%s:%s", welRunnable.input[0], welRunnable.input[1]));
            HttpRestCloudService.changeRestfulApi();
            mHandler.post(welRunnable);
        });

        //病房号
        findViewById(R.id.register_ward_input_layout).setOnClickListener(view -> {
            if ("请选择病区".equals(((TextView) findViewById(R.id.register_office_input)).getText().toString())) {
                ToastUtils.showShort("请选择病区");
                return;
            }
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
                    mSelectOfficeView = new SelectOfficeView(WelcomeDoorActivity.this,
                            p_hospitals, v1 -> {
                        ViewGroup viewGroup = (ViewGroup) v1.getParent();
                        int index = viewGroup.indexOfChild(v1);
                        for (int i = 0; i < viewGroup.getChildCount(); i++) {
                            if (i != index)
                                viewGroup.getChildAt(i).setEnabled(true);
                        }
                        v1.setEnabled(false);

                        welRunnable.wardName = ((TextView) v1).getText().toString();
                        welRunnable.wardID = new String((String) v1.getTag());
                        ((TextView) findViewById(R.id.register_ward_input)).setText(((TextView) v1).getText().toString());
                        dismiss();
                    });
                    mSelectOfficeView.setFocusable(false);
                    mSelectOfficeView.setTouchable(true);
                    mSelectOfficeView.setOutsideTouchable(true);
                    mSelectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
                        /*WindowManager.LayoutParams lp = getWindow().getAttributes();
                        lp.alpha=.5f;
                        getWindow().setAttributes(lp);
                        selectOfficeView.setOnDismissListener(() -> {
                            lp.alpha=1;
                            getWindow().setAttributes(lp);
                        });*/
                    mSelectOfficeView.showAsDropDown(findViewById(R.id.register_ward_input_layout));
                }

                @Override
                public void onFailure(Throwable t) {
                    ToastUtils.show(t.getMessage(), Toast.LENGTH_SHORT);
                }
            });
        });
        findViewById(R.id.layout_login).setOnClickListener(view -> {
            try {
                if (StringUtils.isBlank(welRunnable.officeID)) {
                    ToastUtils.showShort("病区不能为空");
                    return;
                } else if (StringUtils.isBlank(welRunnable.wardID)) {
                    ToastUtils.showShort("病房号不能为空");
                    return;
                }
                if (ButtonUtils.isButtonLock(1500)) {
                    ToastUtils.show("登录中，请稍候...", Toast.LENGTH_LONG);
                    return;
                }
                //重新连接rabbit
                Plat.OFFICEID = welRunnable.officeID;
                Plat.WARDID = welRunnable.wardID;
                BaseApplication.initRabbit();

                Manage.refreshConfig(input[0], input[1], welRunnable.officeID,
                        welRunnable.officeNmae, welRunnable.wardID, welRunnable.wardName, "", "", "", "");
            } catch (IOException ignored) {
            }
            view.postDelayed(() -> {
                HttpRestCloudService.HTTP_REQUEST_TIMES = Integer.MIN_VALUE;
                HttpRestCloudService.ModelHttp.refresh();
            }, 1300);

        });
        findViewById(R.id.layout_exit).setOnClickListener(view -> {
            WelcomeDoorActivity.this.finish();
            System.exit(0);
        });
    }

    private Handler mHandlePop = new Handler();

    private void dismiss() {
        mHandlePop.removeCallbacksAndMessages(null);
        mHandlePop.postDelayed(() -> {
            if (mSelectOfficeView != null)
                mSelectOfficeView.dismiss();
        }, 250);
    }

    @Override
    public void onBackPressed() {
        if (mSelectOfficeView != null && mSelectOfficeView.isShowing())
            mSelectOfficeView.dismiss();
        else
            super.onBackPressed();
    }

    @Override
    protected void initFinish() {
        findViewById(R.id.finish_door).setVisibility(View.VISIBLE);
        findViewById(R.id.finish_door).setOnClickListener(v -> finish());
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DisplayUtils.hideBottomNav(getWindow());
        setContentView(R.layout.welcome_layout);
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        wifiManager.setWifiEnabled(true);
        DisplayUtils.hideBottomNav(getWindow());
        dispose();
        mDisposable = Observable.interval(0, 20, TimeUnit.SECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(aLong -> checkPing(),
                        throwable -> Log.e(TAG, "accept: 轮询获取网络状态异常"));
    }

    private boolean mFlagPing;
    private Disposable mDisposable;
    private boolean mIsResume;
    private int mDisconnectCount;

    private void dispose() {
        if (mDisposable != null && !mDisposable.isDisposed()) {
            mDisposable.dispose();
            mDisposable = null;
        }
    }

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
                    }
                }
            }, 5000);

        } else {
            ToastUtils.showShort("服务器ip不合法");
        }
    }

    private void resetWifi() {
        WifiManager wifiManager =
                (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            if (wifiManager.isWifiEnabled()) {
                boolean reconnect = wifiManager.reconnect();
                ToastUtils.showLong(reconnect ? "wifi重连成功" : "wifi重连失败");
            } else {
                wifiManager.setWifiEnabled(true);
                boolean reconnect = wifiManager.reconnect();
                ToastUtils.showLong(reconnect ? "开启wifi之后重连成功" : "开启wifi之后重连失败");
            }
        }
    }

    /*private void postWifiDisconnect() {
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
        call.enqueue(new retrofit2.Callback<RCRespone.LogResponse>() {
            @Override
            public void onResponse(Call<RCRespone.LogResponse> call, Response<RCRespone.LogResponse> response) {
                Log.e(TAG, "onResponse: 成功");
            }

            @Override
            public void onFailure(Call<RCRespone.LogResponse> call, Throwable t) {
                Log.e(TAG, "onFailure: 失败");
            }
        });
    }*/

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

    @Subscribe()
    public void onEvent(Event.AppInitEvent event) {
        VLog.i(Plat.PlatConfig.INIT_TAG, "WelcomeActivity Event.AppInitEvent complete ,and start ready login");
        if (Manage.isAutoLogin()) {
            HttpRestCloudService.HTTP_REQUEST_TIMES = Integer.MIN_VALUE;
            HttpRestCloudService.ModelHttp.refresh();
        } else {
            initRegister();
        }
    }

    @Subscribe()
    public void onEvent(Event.AppHttpDataInitErrorEvent event) {
        if (event.isSuccess) {
            endViewCover(MainActivity.class);
        } else {
            initFinish();
            initRegister();
            ToastUtils.showShort("获取服务失败，请检查网络");
        }
    }

    // 用户权限 申请 的回调方法
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == BaseActivity.permissionsRequestCode) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (grantResults.length > 0) {//安全写法，如果小于0，肯定会出错了
                    for (int i = 0; i < grantResults.length; i++) {
                        int grantResult = grantResults[i];
                        switch (grantResult) {
                            case PackageManager.PERMISSION_GRANTED://同意授权0
                                if (!Settings.System.canWrite(WelcomeDoorActivity.this)) {
                                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                                    intent.setData(Uri.parse("package:" + WelcomeDoorActivity.this.getPackageName()));
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    //                                    BaseActivity.this.startActivity(intent);
                                }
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
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    ToastUtils.showShort("申请系统弹框失败，呼叫等功能无法使用");
                }
            }
        }
    }


    @Override
    protected void onDestroy() {
        dispose();
        super.onDestroy();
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

    private static final int REQUEST_MAINACTIVITY = 1002;

    @Override
    public void endViewCover(Class clazz) {
        startActivityForResult(new Intent(this, clazz), REQUEST_MAINACTIVITY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_CANCELED && requestCode == REQUEST_MAINACTIVITY) {
            ViewStub viewStub = findViewById(R.id.welcome_register_viewstub);
            if (viewStub != null && viewStub.getParent() != null) {
                initRegister();
            }
        }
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

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            if (isSoftShowing()) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(getWindow().getDecorView().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private boolean isSoftShowing() {
        //获取当前屏幕内容的高度
        int screenHeight = getWindow().getDecorView().getHeight();
        //获取View可见区域的bottom
        Rect rect = new Rect();
        getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
        return screenHeight - rect.bottom > 200;
    }
}
