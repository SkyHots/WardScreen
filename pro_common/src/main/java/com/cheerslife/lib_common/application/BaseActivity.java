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

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.Manage;
import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.skin.base.BaseSkinActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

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
        EventUtils.regist(this);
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
    }

    long[] lastTimes = new long[1];
    protected abstract void onCreateInit();
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        if (Plat.IsContextInit)
            Plat.handler.post(() -> {
                Manage.doTimeEvent(event, lastTimes);
            });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        UIService.getInstance().detachActivity(mFormKey);
        EventUtils.unregist(this);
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


    public static boolean initPermission(String[] permissions, Activity activity) {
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
            }
        }
        Plat.ISPERMISSION = true;
//        try {
//            Plat.pullConfigXml();
//        } catch (IOException e) {
//        }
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

    final static public int permissionsRequestCode = 100;
    final static public int action_manage_overlay_permission = 200;


}

