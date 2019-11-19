package com.cheerslife.pro_door.page;

import android.os.Bundle;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.adapter.ManagerAdapter;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.pro_door.R;
import com.cheerslife.ui.service.UIService;
import com.github.chrisbanes.photoview.PhotoView;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
public class FullScreenPage extends BaseFragment {
    @Override
    protected void initWidget() {
        PhotoView imageView = mRootView.findViewById(R.id.image);
        mRootView.findViewById(R.id.fl_back).setOnClickListener(v -> {
            UIService.getInstance().popBack();
        });

        Bundle bundle = getArguments();
        String url = bundle.getString("URL");
        Glide.with(getActivity()).load(url).apply(new RequestOptions().fitCenter()).into(imageView);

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
