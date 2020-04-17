package com.cheerslife.pro_door.page;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_door.R;
import com.cheerslife.ui.service.UIService;

/**
 * @Created by    Administrator
 * @CreateTime 2020/5/9 10:16
 */

public class DoorQRCodePage extends BaseFragment {

    private static final String TAG = "DoorQRCodePage";

    @Override
    protected void initWidget() {
        initDefaultwidget();

    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_qrcode;
    }


    protected void initDefaultwidget() {
        mRootView.findViewById(R.id.fl_back).setOnClickListener(v -> UIService.getInstance().popBack());
    }
}
