package com.cheerslife.lib_common.application;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.iinterface.IWelcomeActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;

/**
 * Author:rent
 * date:2019/3/12
 * des:
 */
public abstract class RegisterWelcomeActivity extends AppCompatActivity implements IWelcomeActivity {
    protected abstract int getRegisterContentView();//获取注册页面

    protected abstract int getWelcomeContentView();//获取欢迎页面

    protected abstract void initRegister();//初始化注册页

    protected abstract void initWelEnter();//初始化欢迎页

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(Plat.PlatConfig.INIT_TAG, "WelcomeActivity onCreate");
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        if (prefs.getBoolean("register", false)) {
            setContentView(getRegisterContentView());
            initRegister();
        } else {
            setContentView(getWelcomeContentView());
            initWelEnter();
            startViewCover();
        }
    }

    protected ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            // TODO Auto-generated method stub
            getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            getWindow().getDecorView().postDelayed(() -> {
                BaseApplication app = (BaseApplication) Plat.app;
                Plat.init(app);//
                HttpRestCloudService.initRestfulApi();
                app.initThrid();//
                app.initModule();//
                app.startUI();//
                ToastUtils.showShort("系统初始化完毕");
            }, 1000);
        }
    };


    @Override
    public void startViewCover() {
        getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    @Override
    public void endViewCover(Class clazz) {
        startActivity(new Intent(this, clazz));
        finish();
    }


}
