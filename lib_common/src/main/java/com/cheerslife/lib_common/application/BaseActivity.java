package com.cheerslife.lib_common.application;

import android.arch.lifecycle.ViewModel;
import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.app.FragmentActivity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.skin.base.BaseSkinActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.ui.service.UIService;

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
        nTitleDateViewModel = ViewModelProviders.of(this).get(TitleDateViewModel.class);
        super.onCreate(savedInstanceState);
//        myApplication = (BaseApplication) getApplicationContext();
        setContentView(R.layout.libui_abs_activity);

        if (needBaseButterKnife()) {
            ButterKnife.bind(this);
        }
        mFormKey = createFormKey();
        UIService.getInstance().attachActivity(mFormKey, this, null);
        init();
//        myApplication.addActivity(this);
        hideBottomUIMenu();
    }


    protected abstract void init();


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
}

