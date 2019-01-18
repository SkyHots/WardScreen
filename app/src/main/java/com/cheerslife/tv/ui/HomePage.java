package com.cheerslife.tv.ui;

import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.R;
import com.cheerslife.tv.pro_education.EduPageKey;
import com.cheerslife.tv.pro_internet_things.InternetThingsPageKey;
import com.cheerslife.tv.pro_message.MessagePageKey;
import com.cheerslife.tv.pro_nursedoc.NuDocPageKey;
import com.cheerslife.tv.pro_nursing.NursePageKey;
import com.cheerslife.tv.pro_patient.PatientPageKey;
import com.cheerslife.tv.pro_scheduling.SchedulePageKey;
import com.cheerslife.tv.pro_setting.SettingPageKey;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.ToastUtils;

import java.lang.reflect.Field;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/11/12
 * des:
 */
public class HomePage extends BaseFragment {
    @BindView(R.id.home_viewpager)
    ViewPager home_viewpager;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(this, mRootView);
        }
//        home_viewpager.setPageTransformer(true, new ZoomOutPageTransformer());
        home_viewpager.setOffscreenPageLimit(9);
        home_viewpager.setAdapter(new FragmentPagerAdapter(getChildFragmentManager()) {
            @Override
            public Fragment getItem(int i) {
                Fragment fragment = null;
                switch (i) {
                    case 0:
                        fragment = (Fragment) UIService.getInstance().createPage(NursePageKey.NursePage);
                        break;
                    case 1:
                        fragment = (Fragment) UIService.getInstance().createPage(PatientPageKey.PatientPageKey);
                        break;
                    case 2:
                        fragment = (Fragment) UIService.getInstance().createPage(EduPageKey.EduPage);
                        break;
                    case 3:
                        fragment = (Fragment) UIService.getInstance().createPage(NuDocPageKey.NuDocPage);
                        break;
                    case 4:
                        fragment = (Fragment) UIService.getInstance().createPage(SchedulePageKey.SchedulingPage);
                        break;
                    case 5:
                        fragment = (Fragment) UIService.getInstance().createPage(InternetThingsPageKey.InternetThingsPage);
                        break;
                    case 6:
                        fragment = (Fragment) UIService.getInstance().createPage(MessagePageKey.MessagePage);
                        break;
                    case 8:
                        fragment = (Fragment) UIService.getInstance().createPage(SettingPageKey.SettingMainPage);
                        break;
                    default:
                        fragment = new Fragment();
                        break;
                }

                Bundle bundle = new Bundle();
                bundle.putInt("index", i);
                fragment.setArguments(bundle);
                return fragment;
            }

            @Override
            public int getCount() {
                return 9;
            }
        });
        home_viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            Runnable runnable = () -> startWhiteBoard();

            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {
                if (i == 7)
                    Plat.handler.postDelayed(runnable, 3 * 1000);
                else
                    Plat.handler.removeCallbacks(runnable);
                LinearLayout layout = mRootView.getRootView().findViewById(R.id.navigation_layout_linear);
                ColorStateList colorStateList = null;
                int[] colors = new int[0];
                for (int j = 0; j < layout.getChildCount(); j++) {
                    IconTextView iconTextView = (IconTextView) ((LinearLayout) layout.getChildAt(j)).getChildAt(0);
                    GradientDrawable drawable = (GradientDrawable) iconTextView.getBackground().getCurrent();
                    try {
                        Field field = GradientDrawable.class.getDeclaredField("mGradientState");
                        field.setAccessible(true);
                        Object mGradientState = field.get(drawable);
                        Class clazz = mGradientState.getClass();
                        Field field1 = clazz.getDeclaredField("mStrokeColors");
                        colorStateList = (ColorStateList) field1.get(mGradientState);
                        Field field2 = colorStateList.getClass().getDeclaredField("mColors");
                        field2.setAccessible(true);
                        colors = (int[]) field2.get(colorStateList);
//                        drawable.setColor(colorStateList);
//                    iconTextView.setBackground(drawable);
                    } catch (NoSuchFieldException e) {
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }

                    if (i == j) {//选中
                        drawable.setColor(colorStateList);
                        iconTextView.setBackground(drawable);
                        iconTextView.setTextColor(HomePage.this.getResources().getColor(R.color.libui_White, null));
                    } else {
                        drawable.setColor(HomePage.this.getResources().getColor(R.color.libui_White, null));
                        iconTextView.setTextColor(colors[0]);
                    }
                }
            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });

        LinearLayout layout = mRootView.getRootView().findViewById(R.id.navigation_layout_linear);
        for (int i = 0; i < layout.getChildCount(); i++) {
            int finalI = i;
            layout.getChildAt(i).setOnClickListener(v -> {
                UIService.getInstance().returnHome();
                if (finalI == 7) {
                    startWhiteBoard();
                    return;
                }
                home_viewpager.setCurrentItem(finalI);
            });
        }
    }



    private void startWhiteBoard() {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName("com.cvte.maxhub.whiteboard",
                    "com.cvte.maxhub.whiteboard.activity.PlainWhiteboardActivity"));
            startActivity(intent);
        } catch (Exception e) {
        }

    }

    @Override
    protected int getLayoutId() {
        return R.layout.homepage_layout_viewpager;
    }

    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }

}
