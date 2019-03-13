package com.cheerslife.tv.ui.form;


import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.RegisterWelcomeActivity;
import com.cheerslife.tv.R;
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
            ((TextView) findViewById(R.id.welcome_layout_content_text)).setText("启动失败");
            ((ProgressBar) findViewById(R.id.progressBarHorizontal)).setVisibility(View.INVISIBLE);
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(this, dpValue);
    }


}
