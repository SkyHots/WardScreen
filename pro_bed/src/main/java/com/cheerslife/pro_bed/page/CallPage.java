package com.cheerslife.pro_bed.page;


import android.view.MotionEvent;
import android.view.View;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;

/**
 * @Created by    Administrator
 * @CreateTime 2019/8/30 10:39
 * @Des 呼叫
 */

public class CallPage extends BaseFragment {

    @Override
    protected void initWidget() {

    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_call_page;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        UIService.getInstance().popBack();
        return super.onTouch(v, event);
    }
}
