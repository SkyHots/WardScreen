package com.cheerslife.tv.ui.form;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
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
import com.cheerslife.lib_common.application.RegisterWelcomeActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.tv.ui.view.SelectOfficeView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import io.realm.ImportFlag;
import retrofit2.Call;


public class WelcomeBedActivity extends RegisterWelcomeActivity {
    class WelRunnable implements Runnable {
        private String[] input;
        private View desView;

        public void setInput(String[] input) {
            this.input = input;
        }

        public void setDecView(View dest) {
            desView = dest;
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
            try {
                getHttpInitAndDoOffice(input, new Callback<List<P_Hospital>>() {
                    @Override
                    public void onSuccess(List<P_Hospital> p_hospitals) {
                        hospitals.clear();
                        hospitals.addAll(p_hospitals);
                        SelectOfficeView selectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
                                hospitals, v1 -> {
                            ViewGroup viewGroup = (ViewGroup) v1.getParent();
                            int index = viewGroup.indexOfChild(v1);
                            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                                if (i != index)
                                    viewGroup.getChildAt(i).setEnabled(true);
                            }
                            v1.setEnabled(false);
                            officeNmae = ((TextView) v1).getText().toString();
                            officeID = new String((String) v1.getTag());
                            ((TextView) findViewById(R.id.register_office_input)).setText(officeNmae);
                            ((TextView) findViewById(R.id.register_ward_input)).setText("请选择病房号");
                            ((TextView) findViewById(R.id.register_bed_input)).setText("请选择病床号");
                        });
                        selectOfficeView.setFocusable(false);
                        selectOfficeView.setOutsideTouchable(true);
                        selectOfficeView.setTouchable(true);
                        selectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
                        selectOfficeView.showAsDropDown(findViewById(R.id.register_office_input_layout));
                    }

                    @Override
                    public void onFailure(Throwable t) {

                    }
                });
            } catch (Exception e) {
            }
        }
    }

    private Handler handler = new Handler();

    private void getHttpInitAndDoOffice(String[] string, Callback<List<P_Hospital>> callback) throws Exception {
        RestfulService.getInstance().setDefaultHost(
                String.format("http://%s:%s", string[0], string[1]));
        HttpRestCloudService.initRestfulApi();
        HttpRestCloudService.FindOfficeNames(callback);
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
        viewStub.inflate();
        final String[] input = new String[2];
        final WelRunnable welRunnable = new WelRunnable();
        ((EditText) findViewById(R.id.register_ip_input)).setText(Plat.DEFAULT_HOST);
        ((EditText) findViewById(R.id.register_port_input)).setText(String.valueOf(Plat.DEFAULT_PORT));
        input[0] = Plat.DEFAULT_HOST;
        input[1] = String.valueOf(Plat.DEFAULT_PORT);
        welRunnable.setInput(input);
        ((EditText) findViewById(R.id.register_ip_input)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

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
                handler.removeCallbacks(welRunnable);
                //                if (Utils.isIPMatching(input[0]) && StringUtils.isNotBlank(input[1])) {
                //                    welRunnable.setInput(input);
                //                    welRunnable.setDecView(findViewById(R.id.register_ip_input));
                //                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        ((EditText) findViewById(R.id.register_port_input)).addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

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
                handler.removeCallbacks(welRunnable);
                //                if (Utils.isIPMatching(input[0]) && StringUtils.isNotBlank(input[1])) {
                //                    handler.removeCallbacks(welRunnable);
                //                    welRunnable.setInput(input);
                //                    welRunnable.setDecView(findViewById(R.id.register_office_input_layout));
                //                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        //        final boolean[] mSoftShow = new boolean[]{true};
        findViewById(R.id.register_office_input).setOnClickListener(view -> {
            if (ButtonUtils.isButtonLock(1000))
                return;
            /*if (mSoftShow[0]) {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS);
            }*/
            handler.removeCallbacks(welRunnable);
            handler.postDelayed(welRunnable, 500);
        });

        findViewById(R.id.register_ward_input_layout).setOnClickListener(view -> {
            if (ButtonUtils.isButtonLock(1000))
                return;
            /*if (mSoftShow[0]) {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS);
            }*/
            if (!TextUtils.isEmpty(welRunnable.officeID)) {
                HttpRestCloudService.FindWardNames(welRunnable.officeID, new Callback<List<P_Ward>>() {
                    @Override
                    public void onSuccess(List<P_Ward> p_wards) {
                        if (p_wards == null)
                            return;
                        List<P_Hospital> p_hospitals = Lists.newArrayList();
                        for (P_Ward ward : p_wards) {
                            P_Hospital p_hospital = new P_Hospital();
                            p_hospital.setOfficeID(ward.getWardID());
                            p_hospital.setOfficeName(ward.getWardName());
                            p_hospitals.add(p_hospital);
                        }
                        SelectOfficeView selectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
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
                            ((TextView) findViewById(R.id.register_bed_input)).setText("请选择病床号");
                        });
                        selectOfficeView.setFocusable(false);
                        selectOfficeView.setOutsideTouchable(true);
                        selectOfficeView.setTouchable(true);
                        selectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
                        selectOfficeView.showAsDropDown(findViewById(R.id.register_ward_input_layout));
                    }

                    @Override
                    public void onFailure(Throwable t) {

                    }
                });
            }
        });

        findViewById(R.id.register_bed_input_layout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ButtonUtils.isButtonLock(1000))
                    return;
                /*if (mSoftShow[0]) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS);
                }*/
                if (!TextUtils.isEmpty(welRunnable.officeID) && !TextUtils.isEmpty(welRunnable.wardID)) {
                    Call<RCRespone.DoorWayBedNoListInfoRes> call =
                            HttpRestCloudService.getInstance().FindDoorwayScreenBedNoList(welRunnable.officeID,
                                    welRunnable.wardID);
                    call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoListInfoRes>(null) {
                        @Override
                        protected boolean afterSuccess(RCRespone.DoorWayBedNoListInfoRes bedNoListInfoRes) {
                            List<P_DoorBed> doorBeds = null;
                            if (bedNoListInfoRes != null) {
                                doorBeds = bedNoListInfoRes.DATA;
                            }
                            if (doorBeds == null)
                                doorBeds = Lists.newArrayList();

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
                            SelectOfficeView selectOfficeView = new SelectOfficeView(WelcomeBedActivity.this,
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
                                Log.i("20190723", Arrays.toString(strings));
                                welRunnable.hisbedNo = strings[0];
                                welRunnable.inhosID = strings[1];
                                welRunnable.inHosTimes = Integer.parseInt(strings[2]);
                                ((TextView) findViewById(R.id.register_bed_input)).setText(((TextView) v1).getText().toString());
                            });
                            selectOfficeView.setFocusable(false);
                            selectOfficeView.setOutsideTouchable(true);
                            selectOfficeView.setTouchable(true);
                            selectOfficeView.setBackgroundDrawable(getResources().getDrawable(R.drawable.shape_select_popue_win));
                            selectOfficeView.showAsDropDown(findViewById(R.id.register_bed_input_layout));

                            return super.afterSuccess(bedNoListInfoRes);
                        }
                    });
                }
            }
        });
        findViewById(R.id.layout_login).setOnClickListener(view -> {
            //            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(WelcomeActivity.this);
            //            SharedPreferences.Editor editor = prefs.edit();
            //            editor.putBoolean("register", false);
            //            editor.putString("HOSNAME", null);
            //            editor.putString("OFFICEID", welRunnable.officeID);
            //            editor.putString("OFFICENAME", welRunnable.officeNmae);
            //            editor.putString("WARDNAME", welRunnable.wardName);
            //            editor.putString("WARDID", welRunnable.wardID);
            //            editor.putString("DEFAULT_HOST", ServerOpt.ecsHost);
            //            editor.putInt("DEFAULT_PORT", ServerOpt.ecsPort);
            //            editor.commit();

            Manage.requestAndSave(welRunnable.officeID, welRunnable.hisbedNo, new Callback() {
                @Override
                public void onSuccess(Object bed) {
                    try {
                        Manage.refreshConfig(input[0], input[1], welRunnable.officeID,
                                welRunnable.officeNmae, welRunnable.wardID, welRunnable.wardName, welRunnable.bedNo,
                                welRunnable.hisbedNo, welRunnable.inhosID, String.valueOf(welRunnable.inHosTimes));
                        P_DoorBed doorBed = (P_DoorBed) bed;
                        doorBed.init(null);
                        Plat.getRealm().executeTransaction(realm -> realm.copyToRealmOrUpdate(doorBed,
                                ImportFlag.CHECK_SAME_VALUES_BEFORE_SET));
                    } catch (IOException e) {
                    }
                    view.postDelayed(() -> {
                        initWelEnter();
                        P_DoorBed doorBed = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO)
                                .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
                        if (doorBed != null && doorBed.getPatientInfo() != null)
                            HttpRestCloudService.ModelHttp.refresh();
                        else {
                            endViewCover(MainActivity.class);
                        }
                    }, 1000);
                }

                @Override
                public void onFailure(Throwable t) {
                    ToastUtils.showShort("服务返回失败");
                }
            });
        });
        findViewById(R.id.layout_exit).setOnClickListener(view -> {
            WelcomeBedActivity.this.finish();
        });
        //监听软键盘的状态
        /*new KeyBoardShowListener(WelcomeBedActivity.this).setKeyboardListener(
                visible -> {
                    if (visible) {
                        //软键盘已弹出
                        mSoftShow[0] = true;
                    } else {
                        //软键盘未弹出
                        mSoftShow[0] = false;
                    }
                }, WelcomeBedActivity.this);*/

    }

    @Override
    protected void initWelEnter() {

    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DisplayUtils.hideBottomNav(getWindow());
        setContentView(R.layout.welcome_layout_bed);
        DisplayUtils.hideBottomNav(getWindow());
    }

    @Subscribe()
    public void onEvent(Event.AppInitEvent event) {
        VLog.i(Plat.PlatConfig.INIT_TAG, "WelcomeActivity Event.AppInitEvent complete ,and start ready login");
        if (Manage.isAutoLogin()) {
            Manage.requestAndSave(Plat.OFFICEID, Plat.HISBEDNO, new Callback() {
                @Override
                public void onSuccess(Object o) {
                    HttpRestCloudService.ModelHttp.refresh();
                }

                @Override
                public void onFailure(Throwable t) {
                    ToastUtils.showShort("服务返回失败");
                }
            });
        } else {
            initRegister();
        }
    }

    @Subscribe()
    public void onEvent(Event.HttpRefreshEvent event) {
        endViewCover(MainActivity.class);
    }

    @Subscribe()
    public void onEvent(Event.AppHttpDataInitErrorEvent event) {
        if (event.isSuccess) {
        } else {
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
                                if (!Settings.System.canWrite(WelcomeBedActivity.this)) {
                                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                                    intent.setData(Uri.parse("package:" + WelcomeBedActivity.this.getPackageName()));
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
                    //                    try {
                    //                        if (Plat.ISPERMISSION) {
                    //
                    //                        }
                    //                    } catch (IOException e) {
                    //                    }
                }
            }
        }
        if (requestCode == BaseActivity.action_manage_overlay_permission) {
            if (!Settings.canDrawOverlays(this)) {
                ToastUtils.show("申请系统弹框失败，呼叫等功能无法使用", Toast.LENGTH_SHORT);
            }
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

    @Override
    public void endViewCover(Class clazz) {
        startActivityForResult(new Intent(this, clazz), REQUEST_MAINACTIVITY);
    }

    private static final int REQUEST_MAINACTIVITY = 1002;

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
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            if (DisplayUtils.isSoftShowing(getWindow())) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(getWindow().getDecorView().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
        return super.dispatchTouchEvent(ev);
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
    protected void onPause() {
        super.onPause();
    }
}
