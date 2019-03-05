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

    ViewTreeObserver.OnGlobalLayoutListener listener = this::onGlobalLayout;

    private void onGlobalLayout() {
        (getWindow().findViewById(Window.ID_ANDROID_CONTENT)).
                getViewTreeObserver().removeOnGlobalLayoutListener(listener);
        initAlertWindowManager();
    }

    private void initAlertWindowManager() {
//        if (!AlertWindowManager.getInstance().hasInit()) {
//            AlertWindowManager.getInstance().init(RootPlat.app);
//        }

        if (!AlertWindowManager.getInstance().hasInit()) {
            if (Settings.canDrawOverlays(this)) {
                AlertWindowManager.getInstance().init(RootPlat.app, this);
                ToastUtils.showShort(Plat.SYNC_TIME ? "同步时间成功" : "同步时间失败");
            } else {
//                AlertWindowManager.getInstance().init(RootPlat.app, this);
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, action_manage_overlay_permission);
                ToastUtils.showShort("需要申请全局弹框权限");
            }
        }
    }

    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.i(Plat.BuildConfig.INIT_TAG, "MainActivity onCreate");
//        ToastUtils.showShort(Plat.SYNC_TIME ? "同步时间成功" : "同步时间失败");
        DisplayUtils.hideBottomNav(getWindow());
        nTitleDateViewModel = ViewModelProviders.of(this).get(TitleDateViewModel.class);
        super.onCreate(savedInstanceState);
        initPermission(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE, Manifest.permission.INTERNET}, this);

        (getWindow().findViewById(Window.ID_ANDROID_CONTENT)).
                getViewTreeObserver().addOnGlobalLayoutListener(listener);

    }

    @TargetApi(Build.VERSION_CODES.M)
    private void getOverlayPermission() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, 0);
    }

    @Override
    protected String createFormKey() {
        return FORM_KEY;
    }

    @Subscribe
    public void onEvent(com.cheerslife.events.Event.HomePageEvent event) {
        if (event.isHomePage)
            findViewById(R.id.navigation_return_linear).setVisibility(View.GONE);
        else
            findViewById(R.id.navigation_return_linear).setVisibility(View.VISIBLE);
    }

    @Override
    protected void init() {
        FrameLayout frame = findViewById(R.id.main_fragment);
        getLayoutInflater().inflate(R.layout.bottom_navigation_layout, (ViewGroup) frame.getParent(), true);
        navigation_frame = findViewById(R.id.navigation_frame);
        mBlackLayout = findViewById(R.id.navigation_black_frame);
        iconTextView = findViewById(R.id.navigation_black_arraw_icontv);
        findViewById(R.id.navigation_return_linear).setOnClickListener(view -> {
            UIService.getInstance().popBack();
        });
        EventUtils.regist(this);

        String str = PreferenceUtils.getString("ScreenSaveImageData", "");
        str = "";
    }

    RelativeLayout navigation_frame;
    FrameLayout mBlackLayout;
    IconTextView iconTextView;

    AnimatorSet animatorIn;

    float[] XY = null;

    long[] lastTimes = new long[1];

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DateTimeEvent event) {
        Plat.handler.post(() -> {
            Manage.doEvent(event, lastTimes);
        });
    }

    private Runnable runnable = () -> {
        Plat.IsAfterTouchDown = true;
    };

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        lastTimes[0] = System.currentTimeMillis();
        float x = event.getX();
        float y = event.getY();

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            Plat.handler.removeCallbacks(runnable);
            Plat.IsAfterTouchDown = false;
            short y_offset = (short) (bottomIsShow ? 984 : 1040);
            if (y > y_offset) {
                super.dispatchTouchEvent(event);
                XY = new float[]{x, y};
                return onTouchEvent(event);
            }
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            if (XY != null) {
                return onTouchEvent(event);
            }
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            Plat.handler.postDelayed(runnable, Plat.BuildConfig.AFTERTOUCHTIME);
            if (XY != null) {
                short y_offset = (short) (bottomIsShow ? 984 : 1040);
                float offsetY = XY[1] - y;
                if (x > 1750 && x < 1920 && y > y_offset) {
                    if (!bottomIsShow)
                        animationIn();
                    else
                        animationOut();
                    XY = null;
                    return onTouchEvent(event);
                }
                if (offsetY > 100) {
                    if (!bottomIsShow)
                        animationIn();
                    XY = null;
                    return onTouchEvent(event);
                } else if (offsetY < -30) {
                    if (bottomIsShow)
                        animationOut();
                    XY = null;
                    return onTouchEvent(event);
                }
            }
            XY = null;
        } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
            Plat.handler.postDelayed(runnable, Plat.BuildConfig.AFTERTOUCHTIME);
        }
        return super.dispatchTouchEvent(event);
    }

    Rotate3dAnimation rotateIn;

    private void animationIn() {
        if (animatorIn == null) {
            ObjectAnimator moveIn = ObjectAnimator.ofFloat(navigation_frame, "translationY",
                    0, -navigation_frame.getHeight());
//            moveIn.setInterpolator(new AnticipateOvershootInterpolator());
            ObjectAnimator fadeIn = ObjectAnimator.ofFloat(navigation_frame, "alpha", 0f, 1f);
            fadeIn.addListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animation) {

                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    if (rotateIn == null) {
                        float centerX = mBlackLayout.getWidth() / 2.0f;
                        float centerY = mBlackLayout.getHeight();
                        rotateIn = new Rotate3dAnimation(-90, -180,
                                centerX, centerY, 0, Rotate3dAnimation.ROTATE_X_AXIS, false);
                        rotateIn.setFillAfter(true);
                        rotateIn.setDuration(50);
                    }
                    mBlackLayout.startAnimation(rotateIn);

                }

                @Override
                public void onAnimationCancel(Animator animation) {

                }

                @Override
                public void onAnimationRepeat(Animator animation) {

                }
            });

            animatorIn = new AnimatorSet();
            animatorIn.play(moveIn).with(fadeIn);
            animatorIn.setDuration(450);
            animatorIn.addListener(new AnimatorListenerAdapter() {

                @Override
                public void onAnimationStart(Animator animation) {
                    super.onAnimationStart(animation);
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    bottomIsShow = true;

                }
            });
        }

        if (!animatorIn.isRunning())
            animatorIn.start();
    }

    boolean bottomIsShow;
    AnimatorSet animatorOut;
    Rotate3dAnimation rotateOut;

    private void animationOut() {
        if (animatorOut == null) {
            ObjectAnimator moveOut = ObjectAnimator.ofFloat(navigation_frame, "translationY",
                    navigation_frame.getTranslationY(), 0);
            ObjectAnimator fadeOut = ObjectAnimator.ofFloat(navigation_frame, "alpha", 1f, 1f);

            animatorOut = new AnimatorSet();
            animatorOut.play(moveOut).with(fadeOut);
            animatorOut.setDuration(300);
            animatorOut.addListener(new AnimatorListenerAdapter() {

                @Override
                public void onAnimationStart(Animator animation) {
                    super.onAnimationStart(animation);
                    if (rotateOut == null) {
                        float centerX = mBlackLayout.getWidth() / 2.0f;
                        float centerY = mBlackLayout.getHeight();
                        rotateOut = new Rotate3dAnimation(-180, 0,
                                centerX, centerY, 0, Rotate3dAnimation.ROTATE_X_AXIS, false);
                        rotateOut.setFillAfter(true);
                        rotateOut.setDuration(150);
                    }
                    mBlackLayout.startAnimation(rotateOut);
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    bottomIsShow = false;
                }
            });
        }
        if (!animatorOut.isRunning())
            animatorOut.start();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // TODO Auto-generated method stub
        if (keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
            if ("HomePage".equals(UIService.getInstance().getTop().getCurrentPageKey())) {
                ToastUtils.showShort(new String("退出程序"));
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        }
        return false;
    }
}
