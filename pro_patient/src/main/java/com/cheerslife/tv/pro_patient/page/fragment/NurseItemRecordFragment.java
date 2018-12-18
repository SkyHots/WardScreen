package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;

import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/12/14
 * des:
 */
public class NurseItemRecordFragment extends BaseFragment {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    private int UUID;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NurseItemRecordFragment.this, mRootView);
        }
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");

        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        P_Patient patient = viewModel.getPatient(UUID);
        viewModel.getPatientRecords(patient.getInHosID(), null);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.pat_patient_detail_main;
    }
}
