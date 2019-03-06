package com.cheerslife.tv.ui.form;


import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.tv.R;
import com.cheerslife.tv.TVApp;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.Utils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.cheerslife.utils.third.QRCodeUtil;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;
import java.util.List;

import am.widget.wraplayout.WrapLayout;
import cn.wolfspider.autowraplinelayout.AutoWrapLineLayout;
import retrofit2.Call;
import retrofit2.Response;

// startActivity(new Intent(this, MainActivity.class));
//        finish();
public class WelcomeActivity extends AppCompatActivity {
    short step = 0;
    Call mCall;
    String HosName, officeNmae, officeID;
    List<P_Hospital> data = Lists.newArrayList();
    private View.OnClickListener nextClick = v -> {
        if (mCall != null)
            mCall.cancel();
        if (step == 0) {
            Manage.setStep1(WelcomeActivity.this);
            step++;
        } else if (step == 1) {//服务验证页面
            String text = ((EditText) findViewById(R.id.welcome_IP)).getText().toString();
//            if (StringUtils.isNullOrEmpty(text))
////                   || text.split(":").length != 2) || !Utils.isIPMatching(text.split(":")[0]) || !Utils.isPortMatching(text.split(":")[1]))
//                Toast.makeText(WelcomeActivity.this, "请正确填写IP", Toast.LENGTH_SHORT).show();
//            else {
            try {
                ServerOpt.set(text.split(":")[0], Integer.parseInt(text.split(":")[1]));
                RestfulService.getInstance().setDefaultHost(
                        ServerOpt.getRestfulBaseUrl());
                Plat.restfulService = RestfulService.getInstance();
                HttpRestCloudService.initRestfulApi();
                mCall = HttpRestCloudService.GetHospitalName(new Callback<P_Hospital>() {
                    @Override
                    public void onSuccess(P_Hospital p_hospital) {
                        step++;
                        HosName = p_hospital.getHospitalName();
                        Manage.setStep2(p_hospital.getHospitalName(), WelcomeActivity.this);
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        Toast.makeText(WelcomeActivity.this, "获取医院信息失败", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Toast.makeText(WelcomeActivity.this, "请正确填写IP", Toast.LENGTH_SHORT).show();
            }
//            }
        } else if (step == 2) {//医院信息
            mCall = HttpRestCloudService.FindOfficeNames(new Callback<List<P_Hospital>>() {
                @Override
                public void onSuccess(List<P_Hospital> p_hospital) {
                    step++;
                    data.clear();
                    data.addAll(p_hospital);
                    Manage.setStep3(p_hospital, v1 -> {
                        ViewGroup viewGroup = (ViewGroup) v1.getParent();
                        int index = viewGroup.indexOfChild(v1);
                        for (int i = 0; i < viewGroup.getChildCount(); i++) {
                            if (i != index)
                                viewGroup.getChildAt(i).setEnabled(true);
                        }
                        v1.setEnabled(false);
                        officeNmae = ((TextView) v1).getText().toString();
                        officeID = new String((String) v1.getTag());
                    }, WelcomeActivity.this);
                }

                @Override
                public void onFailure(Throwable t) {
                    Toast.makeText(WelcomeActivity.this, "获取科室信息失败", Toast.LENGTH_SHORT).show();
                }
            });
        } else if (step == 3) {//激活页面
            if (StringUtils.isNullOrEmpty(officeNmae)) {
                Toast.makeText(WelcomeActivity.this, "请选择科室", Toast.LENGTH_SHORT).show();
                return;
            }
//            Manage.setStep4(HosName + officeNmae, WelcomeActivity.this);
//            step++;
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("register", false);
            editor.putString("HOSNAME", HosName);
            editor.putString("OFFICEID", officeID);
            editor.putString("OFFICENAME", officeNmae);
            editor.putString("DEFAULT_HOST", ServerOpt.ecsHost);
            editor.putInt("DEFAULT_PORT", ServerOpt.ecsPort);
            editor.commit();
            LinearLayout layout = findViewById(R.id.register_view);
            layout.setVisibility(View.GONE);
            ViewStub viewStub = findViewById(R.id.register_view_start);
            viewStub.inflate();
            initEnter();
        } else if (step == 4) {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("register", false);
            editor.putString("HOSNAME", HosName);
            editor.putString("OFFICEID", officeID);
            editor.putString("OFFICENAME", officeNmae);
            editor.putString("DEFAULT_HOST", ((EditText) findViewById(R.id.welcome_IP)).getText().toString());
            editor.commit();
            LinearLayout layout = findViewById(R.id.register_view);
            layout.setVisibility(View.GONE);
            ViewStub viewStub = findViewById(R.id.register_view_start);
            viewStub.inflate();
            initEnter();
        }
    };

    private View.OnClickListener lastClick = v -> {
        if (mCall != null)
            mCall.cancel();
        step--;
        if (step == 0)//引导页面
            Manage.setStep0(WelcomeActivity.this);
        else if (step == 1)//服务验证页面
            Manage.setStep1(WelcomeActivity.this);
        else if (step == 2) {//医院信息页面
            Manage.setStep2(HosName, WelcomeActivity.this);
            officeNmae = null;
            officeID = null;
            data.clear();
        } else if (step == 3) {//选择科室页面
            Manage.setStep3(data, v1 -> {
                ViewGroup viewGroup = (ViewGroup) v1.getParent();
                int index = viewGroup.indexOfChild(v1);
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    if (i != index)
                        viewGroup.getChildAt(i).setEnabled(true);
                }
                v1.setEnabled(false);
                officeNmae = ((TextView) v1).getText().toString();
                officeID = new String((String) v1.getTag());
            }, WelcomeActivity.this);
        }

    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        Manage.doTime(this);
        Log.i(Plat.BuildConfig.INIT_TAG, "WelcomeActivity onCreate");
        //隐藏虚拟按键，并且全屏
        DisplayUtils.hideBottomNav(getWindow());
        RestfulService.getInstance().init(getApplication());
//        RestfulService.getInstance().setDefaultHost(
//                serverOpt.getRestfulBaseUrl());
        EventUtils.regist(this);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        if (prefs.getBoolean("register", true)) {
            setContentView(R.layout.welcome_register);
            findViewById(R.id.welcome_next).setOnClickListener(nextClick);
            findViewById(R.id.welcome_last).setOnClickListener(lastClick);
        } else {
            setContentView(R.layout.welcome_layout);
            initEnter();
        }
    }


    ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            // TODO Auto-generated method stub
            RelativeLayout relativeLayout = findViewById(R.id.welcome_layout_content);
            relativeLayout.getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(0);
            TVApp app = (TVApp) Plat.app;
            long time = TimeUtils.getNowTime();
            Plat.init(app);//
            int off = (int) (TimeUtils.getNowTime() - time);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(off > 1500 ? 1500 : off, true);
            HttpRestCloudService.initRestfulApi();
            off = (int) (TimeUtils.getNowTime() - time);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(off > 1500 ? 1500 : off, true);
            if (LogLevel.LOG2)
                Log.i(Plat.BuildConfig.INIT_TAG, TimeUtils.getNowTime() - time + "  Plat.init(app)");
            app.initThrid();//
            off = (int) (TimeUtils.getNowTime() - time);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(off > 1500 ? 1500 : off, true);
            Log.i(Plat.BuildConfig.INIT_TAG, TimeUtils.getNowTime() - time + "  app.initThrid()");
            app.initModule();//
            off = (int) (TimeUtils.getNowTime() - time);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(off > 1500 ? 1500 : off, true);
            Log.i(Plat.BuildConfig.INIT_TAG, TimeUtils.getNowTime() - time + "  app.initModule();");
            app.startUI();//
            off = (int) (TimeUtils.getNowTime() - time);
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setProgress(off > 1500 ? 1500 : off, true);
            Log.i(Plat.BuildConfig.INIT_TAG, TimeUtils.getNowTime() - time + "  app.startUI();");
        }
    };

    private void initEnter() {
        RelativeLayout relativeLayout = findViewById(R.id.welcome_layout_content);
        relativeLayout.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }


    @Subscribe()
    public void onEvent(Event.AppInitErrorEvent event) {
        if (event.isSuccess) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            ((TextView) findViewById(R.id.welcome_layout_content_text)).setText("启动失败");
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setVisibility(View.INVISIBLE);
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mCall != null)
            mCall.cancel();
    }

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(this, dpValue);
    }
}
