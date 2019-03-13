package com.cheerslife.tv.ui.form;


import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.view.ViewStub;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.RegisterWelcomeActivity;
import com.cheerslife.mobhelp.R;
import com.cheerslife.utils.api.DisplayUtils;

import org.greenrobot.eventbus.Subscribe;


public class WelcomeActivity extends RegisterWelcomeActivity {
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
    }

    @Override
    protected void initWelEnter() {
        findViewById(R.id.welcome_start).setOnClickListener(v -> {
            ViewStub viewStub = findViewById(R.id.welcome_login_viewstub);
            viewStub.inflate();
        });
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }


    @Subscribe()
    public void onEvent(Event.AppInitErrorEvent event) {
        if (event.isSuccess) {
            endViewCover(MainActivity.class);
        } else {
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}
