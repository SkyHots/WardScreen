package com.cheerslife.tv.pro_nursing.page;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.tv.pro_nursing.R;

import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public class NursePage extends HeadPage {


    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }


    @Override
    protected int getLayoutId() {
        return R.layout.nurse_fragment_home;
    }

    @Override
    protected void initWidget() {
        initDefaultwidget();
    }
}
