package com.cheerslife.pro_door.page;

import com.cheerslife.lib_common.adapter.ManagerAdapter;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_door.R;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
public class FullScreenPage extends BaseFragment {
    @Override
    protected void initWidget() {

    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_fullscreen;
    }

    ManagerAdapter managerAdapter;

    public void setAdapter(ManagerAdapter adapter) {
        managerAdapter = adapter;
    }
}
