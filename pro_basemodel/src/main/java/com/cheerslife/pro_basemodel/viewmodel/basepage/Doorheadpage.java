package com.cheerslife.pro_basemodel.viewmodel.basepage;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.pro_basemodel.R;

/**
 * Author:rent
 * date:2019/7/8
 * des:
 */
abstract public class Doorheadpage extends HeadPage {
    @Override
    protected int initLayoutId() {
        return R.layout.libcom_head_page;
    }

    @Override
    protected void init() {
        if (!mRootView.isInEditMode()) {
            head_page_titlebar = mRootView.findViewById(R.id.head_page_titlebar);
            head_page_pnlmain = mRootView.findViewById(R.id.head_page_pnlmain);
        }
    }

}
