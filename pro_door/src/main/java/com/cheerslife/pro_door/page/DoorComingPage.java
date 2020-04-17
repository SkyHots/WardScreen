package com.cheerslife.pro_door.page;

import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_door.R;
import com.cheerslife.pro_door.view.GestureCloseImpl;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.third.EventUtils;

/**
 * @Created by    Administrator
 * @CreateTime 2020/5/9 10:16
 */

public class DoorComingPage extends BaseFragment {

    private static final String TAG = "DoorQRCodePage";

    private float x1, y1, x2, y2;
    private GestureDetector mGestureDetector;

    @Override
    protected void initWidget() {
        initDefaultwidget();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_coming;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return mGestureDetector.onTouchEvent(event);
    }

    protected void initDefaultwidget() {
        mGestureDetector = new GestureDetector(mActivity, new GestureCloseImpl());
        mRootView.findViewById(R.id.fl_back).setOnClickListener(v -> {
            EventUtils.postEvent(new Event.GreenLampEvent(false));
            UIService.getInstance().popBack();
        });
    }
}
