package com.cheerslife.tv.ui;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.mobhelp.R;
import com.cheerslife.pro_patient.PatPageKey;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;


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
    @BindView(R.id.bot_linear_task)
    LinearLayout bot_linear_task;
    @BindView(R.id.bot_ic_task)
    IconTextView bot_ic_task;
    @BindView(R.id.bot_txt_task)
    TextView bot_txt_task;
    @BindView(R.id.bot_linear_disease)
    LinearLayout bot_linear_disease;
    @BindView(R.id.bot_ic_disease)
    IconTextView bot_ic_disease;
    @BindView(R.id.bot_txt_disease)
    TextView bot_txt_disease;
    @BindView(R.id.bot_linear_person)
    LinearLayout bot_linear_person;
    @BindView(R.id.bot_ic_person)
    IconTextView bot_ic_person;
    @BindView(R.id.bot_txt_person)
    TextView bot_txt_person;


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
                        fragment = (Fragment) UIService.getInstance().createPage(PatPageKey.PatientHomePage);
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
                bot_ic_task.setTextColor(i == 0 ?
                        getResources().getColor(R.color.basemo_home_bottom_ic_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_ic_noselect, null));
                bot_txt_task.setTextColor(i == 0 ?
                        getResources().getColor(R.color.basemo_home_bottom_txt_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_txt_noselect, null));

                bot_ic_disease.setTextColor(i == 1 ?
                        getResources().getColor(R.color.basemo_home_bottom_ic_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_ic_noselect, null));
                bot_txt_disease.setTextColor(i == 1 ?
                        getResources().getColor(R.color.basemo_home_bottom_txt_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_txt_noselect, null));

                bot_ic_person.setTextColor(i == 2 ?
                        getResources().getColor(R.color.basemo_home_bottom_ic_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_ic_noselect, null));
                bot_txt_person.setTextColor(i == 2 ?
                        getResources().getColor(R.color.basemo_home_bottom_txt_selected, null)
                        : getResources().getColor(R.color.basemo_home_bottom_txt_noselect, null));

            }

            @Override
            public void onPageScrollStateChanged(int i) {

            }
        });
        bot_linear_task.setOnClickListener(view -> {
            home_viewpager.setCurrentItem(0);
        });
        bot_linear_disease.setOnClickListener(view -> {
            home_viewpager.setCurrentItem(1);
        });
        bot_linear_person.setOnClickListener(view -> {
            home_viewpager.setCurrentItem(2);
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
