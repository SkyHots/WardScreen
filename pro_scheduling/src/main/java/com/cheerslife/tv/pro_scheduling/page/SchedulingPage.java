package com.cheerslife.tv.pro_scheduling.page;

import android.arch.lifecycle.ViewModelProviders;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.tv.pro_scheduling.R;
import com.cheerslife.tv.pro_scheduling.viewmodel.ScheduleViewModel;

public class SchedulingPage extends HeadPage {
    @Override
    protected void initWidget() {
        ScheduleViewModel viewModel = ViewModelProviders.of(getActivity()).get(ScheduleViewModel.class);
        viewModel.getDayLiveData(null);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.sch_homepage;
    }
}
