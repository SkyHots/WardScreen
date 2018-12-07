package com.cheerslife.tv.ui.form;


import android.content.Context;
import android.content.Intent;

import com.cheerslife.lib_common.application.BasePresenterActivity;
import com.cheerslife.tv.ui.LauncherPresenter.LauncherPresenter;

public class WelcomeActivity extends BasePresenterActivity<LauncherPresenter> {
    @Override
    protected LauncherPresenter initPresenter() {
        return new LauncherPresenter(this);
    }

    @Override
    protected String createFormKey() {
        return null;
    }

    @Override
    protected void init() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }


    @Override
    public Context getContext() {
        return this;
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }
}
