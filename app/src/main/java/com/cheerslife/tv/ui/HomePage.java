package com.cheerslife.tv.ui;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.mobhelp.R;
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.ui.service.UIService;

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
        home_viewpager.setOffscreenPageLimit(3);
        home_viewpager.setAdapter(new FragmentPagerAdapter(getChildFragmentManager()) {
            @Override
            public Fragment getItem(int i) {
                Fragment fragment = null;
                switch (i) {
                    case 1:
                        fragment = (Fragment) UIService.getInstance().createPage(DoorPageKey.DoorMain);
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
                return 3;
            }
        });
        home_viewpager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {

            @Override
            public void onPageScrolled(int i, float v, int i1) {

            }

            @Override
            public void onPageSelected(int i) {

            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });
    }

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
