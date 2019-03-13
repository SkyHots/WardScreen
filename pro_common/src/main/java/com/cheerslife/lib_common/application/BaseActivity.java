package com.cheerslife.lib_common.application;

import android.Manifest;
import android.app.Activity;
import android.arch.lifecycle.ViewModelProviders;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.skin.base.BaseSkinActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ToastUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import butterknife.ButterKnife;

import static android.view.inputmethod.InputMethodManager.HIDE_NOT_ALWAYS;

/**
 * by yzq on 2016/11/2.
 */
public abstract class BaseActivity extends BaseSkinActivity {
    //    public BaseApplication myApplication;
    protected String mFormKey;

    public String getFormKey() {
        return mFormKey;
    }

    abstract protected String createFormKey();

    /**
     * 时间定时ViewModel
     */
    protected TitleDateViewModel nTitleDateViewModel;

    public TitleDateViewModel getnTitleDateViewModel() {
        return nTitleDateViewModel;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        myApplication = (BaseApplication) getApplicationContext();
        setContentView(R.layout.libui_abs_activity);
        nTitleDateViewModel = ViewModelProviders.of(this).get(TitleDateViewModel.class);
        if (needBaseButterKnife()) {
            ButterKnife.bind(this);
        }
        mFormKey = createFormKey();
        UIService.getInstance().attachActivity(mFormKey, this, null);
        onCreateInit();
//        myApplication.addActivity(this);
        hideBottomUIMenu();
    }


    protected abstract void onCreateInit();


    @Override
    protected void onDestroy() {
        super.onDestroy();
        UIService.getInstance().detachActivity(mFormKey);
//        myApplication.removeActivity(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    //隐藏底部虚拟按钮
    protected void hideBottomUIMenu() {
        Window _window = getWindow();
        WindowManager.LayoutParams params = _window.getAttributes();
        params.systemUiVisibility = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE;
        _window.setAttributes(params);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View view = getCurrentFocus();
            if (isShouldHideKeyBord(view, ev) && view != null) {
                hideSoftInput(view.getWindowToken());
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    protected boolean isShouldHideKeyBord(View v, MotionEvent ev) {
        if (v instanceof EditText) {
            int[] l = {0, 0};
            v.getLocationInWindow(l);
            int left = l[0], top = l[1], bottom = top + v.getHeight(), right = left + v.getWidth();
            return !(ev.getX() > left && ev.getX() < right && ev.getY() > top && ev.getY() < bottom);
        }
        return false;
    }

    private void hideSoftInput(IBinder token) {
        if (token != null) {
            InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (manager != null) {
                manager.hideSoftInputFromWindow(token, HIDE_NOT_ALWAYS);
            }
        }
    }

    protected boolean needBaseButterKnife() {
        return false;
    }


    public boolean initPermission(String[] permissions, Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> permissionList = new ArrayList<>();
            for (int i = 0; i < permissions.length; i++) {
                if (ContextCompat.checkSelfPermission(activity, permissions[i]) != PackageManager.PERMISSION_GRANTED) {  //未授权就进行授权
                    permissionList.add(permissions[i]);
                }
            }
            if (!permissionList.isEmpty()) {
                startRequestPermission(permissionList, activity);
                return false;
            } else {
                if (!Settings.System.canWrite(activity)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                    intent.setData(Uri.parse("package:" + activity.getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    BaseActivity.this.startActivity(intent);
                }
                Plat.ISPERMISSION = true;
                try {
                    Plat.pullConfigXml();
                } catch (IOException e) {
                }
            }
        }
        return true;
    }


    // 开始提交请求权限
    private static void startRequestPermission(List<String> permissionList, Activity activity) {
        if (!permissionList.isEmpty()) {
            String[] permissions = permissionList.toArray(new String[permissionList.size()]);
            for (String permisson : permissions) {
                ActivityCompat.shouldShowRequestPermissionRationale(
                        activity, permisson);
            }
            ActivityCompat.requestPermissions(activity, permissions, permissionsRequestCode);
        } else {

        }
    }

    final static private int permissionsRequestCode = 100;
    final static protected int action_manage_overlay_permission = 200;

    // 用户权限 申请 的回调方法
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == permissionsRequestCode) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (grantResults.length > 0) {//安全写法，如果小于0，肯定会出错了
                    for (int i = 0; i < grantResults.length; i++) {
                        int grantResult = grantResults[i];
                        switch (grantResult) {
                            case PackageManager.PERMISSION_GRANTED://同意授权0
                                if (!Settings.System.canWrite(BaseActivity.this)) {
                                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                                    intent.setData(Uri.parse("package:" + BaseActivity.this.getPackageName()));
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
        if (requestCode == action_manage_overlay_permission) {
            if (!Settings.canDrawOverlays(this)) {
                ToastUtils.show("申请系统弹框失败，呼叫等功能无法使用", Toast.LENGTH_SHORT);
            }
        }
    }
}

