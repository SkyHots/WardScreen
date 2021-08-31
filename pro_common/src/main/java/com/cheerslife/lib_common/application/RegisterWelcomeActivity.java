package com.cheerslife.lib_common.application;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.ViewTreeObserver;
import android.widget.Toast;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.iinterface.IWelcomeActivity;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;

/**
 * Author:rent
 * date:2019/3/12
 * des:
 */
public abstract class RegisterWelcomeActivity extends AppCompatActivity implements IWelcomeActivity {
    protected abstract int getRegisterContentView();//获取注册页面

    protected abstract int getWelcomeContentView();//获取欢迎页面

    protected abstract void initRegister();//初始化注册页

    protected abstract void initFinish();//初始化欢迎页

    private String[] permissionBed = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE, Manifest.permission.RECORD_AUDIO};
    private String[] permissionDoor = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE};

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(Plat.PlatConfig.INIT_TAG, "WelcomeActivity onCreate");
        BaseActivity.initPermission(Plat.PlatConfig.DOOR ? permissionDoor : permissionBed, this);
        startViewCover();
    }

    protected ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
        @Override
        public void onGlobalLayout() {
            getWindow().getDecorView().getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            getWindow().getDecorView().postDelayed(() -> {
                if (Plat.ISPERMISSION) {
                    try {
                        Plat.pullConfigXml();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    BaseApplication app = (BaseApplication) Plat.app;
                    Plat.init(app);
                    HttpRestCloudService.initRestfulApi();
                    app.initThrid();
                    app.initModule();
                    app.startUI();
                    EventUtils.postEvent(new Event.AppInitEvent());
                }
            }, 5000);
        }
    };


    @Override
    public void startViewCover() {
        getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }


    public abstract void endViewCover(Class clazz);

    private static final int REQUEST_PERMISSION_SETTING = 1001;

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
                                Plat.ISPERMISSION = true;
                                break;
                            case PackageManager.PERMISSION_DENIED://拒绝授权-1
                                Plat.ISPERMISSION = false;
                                ToastUtils.showShort(permissions[i] + "权限获取失败," + "请前往设置中心打开相应权限");
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                Uri uri = Uri.fromParts("package", getPackageName(), null);
                                intent.setData(uri);
                                startActivityForResult(intent, REQUEST_PERMISSION_SETTING);
                                break;
                        }
                    }
                }
            }
        }
        if (requestCode == BaseActivity.action_manage_overlay_permission) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    ToastUtils.show("申请系统弹框失败，呼叫等功能无法使用", Toast.LENGTH_SHORT);
                }
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_CANCELED && requestCode == REQUEST_PERMISSION_SETTING) {
            //从设置中心返回到APP得到的resultCode是RESULT_CANCELED
            for (String s : Plat.PlatConfig.DOOR ? permissionDoor : permissionBed) {
                Plat.ISPERMISSION = ContextCompat.checkSelfPermission(this, s) == PackageManager.PERMISSION_GRANTED;
            }
            if (!Plat.ISPERMISSION) {
                ToastUtils.showShort("APP申请权限被拒绝");
            }
        }
    }

    @Override
    protected void onDestroy() {
        Settings.System.putInt(getContentResolver(), android.provider.Settings.System.SCREEN_OFF_TIMEOUT, 3 * 60 * 1000);
        super.onDestroy();

    }
}
