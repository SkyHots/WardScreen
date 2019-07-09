package com.cheerslife.pro_door.page;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_basemodel.viewmodel.basepage.Doorheadpage;
import com.cheerslife.pro_door.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.ExtWebView;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
public class DoorIntroPage extends Doorheadpage {
    @Override
    protected void initWidget() {
        initDefaultwidget();
        Bundle bundle = getArguments();
        String url = bundle.getString("URL");
        ExtWebView webView = mRootView.findViewById(R.id.intro_webview);
        webView.loadUrl("www.baidu.com");
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_item_intro;
    }


    protected void initDefaultwidget() {
        setPageCurrentTime(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES), TimeUtils.getNowWeek(),
                TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));

        IconTextView textView = new IconTextView(getContext());
        textView.setText(getResources().getString(R.string.libui_return1));
        textView.setTextColor(Color.WHITE);
        textView.setPadding(0, 5, 0, 0);
        textView.setTextSize(getResources().getDimension(R.dimen.dimen_28_px));
        textView.setOnClickListener(ll -> {
            UIService.getInstance().returnHome();
        });
        setLeftFrame(textView);
    }
}
