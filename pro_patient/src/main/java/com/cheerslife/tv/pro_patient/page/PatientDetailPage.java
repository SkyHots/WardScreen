package com.cheerslife.tv.pro_patient.page;

<<<<<<< HEAD
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.tv.pro_patient.R;
=======
import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.utils.StringUtils;

import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class PatientDetailPage extends BaseFragment {

    @Override
    protected int getLayoutId() {
        return R.layout.pat_patientdetail_page;
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(PatientDetailPage.this, mRootView);
        }
        Bundle bundle = getArguments();
        String id = bundle.getString("patientID");
        if (StringUtils.isBlank(id))
            return;
        UUID = id;
        updatePannel();
        initViewModel();


    }

    String UUID;
    PatientDetail detail;

    protected void initViewModel() {
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(Integer.parseInt(UUID)).observe(this, patientDetail -> {
            detail = patientDetail;
            updatePannel();
        });
    }

    @BindView(R2.id.patientdetail_bed)
    TextView patientdetail_bed;
    @BindView(R2.id.patientdetail_name)
    TextView patientdetail_name;

    @BindView(R2.id.patientdetail_head_ruzhi)
    TextView patientdetail_head_ruzhi;
    @BindView(R2.id.patientdetail_head_level)
    TextView patientdetail_head_level;
    @BindView(R2.id.patientdetail_head_status)
    TextView patientdetail_head_status;

    private void updatePannel() {
        if (detail == null) return;
        patientdetail_bed.setText(detail.getBedText(getContext()));
        patientdetail_name.setText(detail.getNameAndSex(getContext()));
        patientdetail_head_ruzhi.setText(detail.getRuzhi(getContext()));
        patientdetail_head_level.setText(detail.getLevel(getContext()));
        patientdetail_head_status.setText(detail.getSick(getContext()));
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(Integer.parseInt(UUID))
                .removeObservers(this);
    }
}
