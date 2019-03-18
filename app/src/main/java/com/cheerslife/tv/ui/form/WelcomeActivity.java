package com.cheerslife.tv.ui.form;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.View;
import android.view.ViewStub;
import android.widget.Toast;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.application.RegisterWelcomeActivity;
import com.cheerslife.mobhelp.R;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;

import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;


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
            findViewById(R.id.layout_login).setOnClickListener(view -> {
                endViewCover(MainActivity.class);
            });
        });
        BaseActivity.initPermission(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE, Manifest.permission.INTERNET}, this);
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
                                if (!Settings.System.canWrite(WelcomeActivity.this)) {
                                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                                    intent.setData(Uri.parse("package:" + WelcomeActivity.this.getPackageName()));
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
                    try {
                        if (Plat.ISPERMISSION)
                            Plat.pullConfigXml();
                    } catch (IOException e) {
                    }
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

}
