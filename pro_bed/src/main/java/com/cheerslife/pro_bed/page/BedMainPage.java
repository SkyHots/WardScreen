package com.cheerslife.pro_bed.page;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_bed.R;

import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2019/7/10
 * des:
 */
public class BedMainPage extends BaseFragment {
    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(BedMainPage.this, mRootView);
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_main_layout;
    }
}
