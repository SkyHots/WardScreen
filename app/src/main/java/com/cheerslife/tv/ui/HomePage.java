package com.cheerslife.tv.ui;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.View;
import android.widget.LinearLayout;

import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.application.BaseFragment;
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
import com.cheerslife.utils.api.ToastUtils;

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
            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {
                if (i == 7)
                    return;
            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });

        LinearLayout layout = mRootView.getRootView().findViewById(R.id.navigation_layout_linear);
        for (int i = 0; i < layout.getChildCount(); i++) {
            int finalI = i;
            layout.getChildAt(i).setOnClickListener(v -> {
                if (finalI == 7) {
                    startWhiteBoard();
                } else {
                    home_viewpager.setCurrentItem(finalI);
                }
            });
        }


    }

    private void startWhiteBoard() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.cvte.maxhub.whiteboard",
                "com.cvte.maxhub.whiteboard.activity.PlainWhiteboardActivity"));
        startActivity(intent);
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
