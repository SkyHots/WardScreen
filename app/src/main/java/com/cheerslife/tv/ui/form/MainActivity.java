package com.cheerslife.tv.ui.form;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.arch.lifecycle.ViewModelProviders;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.support.v4.content.ContextCompat;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseActivity;
import com.cheerslife.lib_common.viewmodel.TitleDateViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.ui.anim.Rotate3dAnimation;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.PreferenceUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;

import java.util.Calendar;

/**
 * Author:rent
 * date:2018/10/30
 * des:
 */
public class MainActivity extends BaseActivity {
    static final String FORM_KEY = "MainForm";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        nTitleDateViewModel = ViewModelProviders.of(this).get(TitleDateViewModel.class);
        super.onCreate(savedInstanceState);
        initPermission(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.READ_PHONE_STATE, Manifest.permission.INTERNET});
    }

    @Override
    protected String createFormKey() {
        return FORM_KEY;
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

    long lastTimes;

    @Subscribe()
    public void onEvent(Event.DateTimeEvent event) {
        long time = TimeUtils.getNowTime();
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);
        if ((hour == 0 && minute == 0 && second <= 5)
                || (hour == 12 && minute == 0 && second <= 5)) {
            EventUtils.postEvent(new Event.ScreenLockEvent((short) 1));
            return;
        }
        if (TimeUtils.getNowTime() - lastTimes > 3 * 60 * 1000) {
            EventUtils.postEvent(new Event.ScreenLockEvent((short) 0));
        }

    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        lastTimes = System.currentTimeMillis();
        float x = event.getX();
        float y = event.getY();

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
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
            ObjectAnimator fadeOut = ObjectAnimator.ofFloat(navigation_frame, "alpha", 1f, 0f);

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


}
