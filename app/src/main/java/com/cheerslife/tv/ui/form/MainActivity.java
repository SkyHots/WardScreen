package com.cheerslife.tv.ui.form;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.TargetApi;
import android.arch.lifecycle.ViewModelProviders;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
//import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_alert.AlertWindowManager;
import com.cheerslife.tv.R;
import com.cheerslife.ui.anim.Rotate3dAnimation;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/**
 * Author:rent
 * date:2018/10/30
 * des:
 */
public class MainActivity extends BaseActivity {
    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventUtils.unregist(this);
    }


    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(Plat.BuildConfig.INIT_TAG, "MainActivity onCreate");
        super.onCreate(savedInstanceState);
        initPermission(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE, Manifest.permission.INTERNET}, this);
    }

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }

    @Override
    protected void onCreateInit() {
    }

}
