package com.cheerslife.pro_bed.page;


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
        mRootView.findViewById(R.id.family_order_close).setOnClickListener(v -> UIService.getInstance().popBack());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_call_page;
    }


}
