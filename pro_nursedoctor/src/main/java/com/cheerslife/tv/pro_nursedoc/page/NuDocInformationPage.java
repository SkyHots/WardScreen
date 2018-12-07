package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/11/21
 * des:
 */
public class NuDocInformationPage extends BaseFragment {


    @BindView(R2.id.doctor_headurl)
    RoundImageView doctor_headurl;
    @BindView(R2.id.doctor_name)
    TextView doctor_name;
    @BindView(R2.id.doctor_position)
    TextView doctor_position;
    @BindView(R2.id.doctor_index1)
    TextView doctor_index1;
    @BindView(R2.id.doctor_index2)
    TextView doctor_index2;
    @BindView(R2.id.doctor_index3)
    TextView doctor_index3;

    @Override
    protected int getLayoutId() {
        return R.layout.nudoc_fragment_doctor;
    }

    @Override
    protected void initWidget() {
        Bundle bundle = getArguments();
        if (bundle == null)
            return;
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NuDocInformationPage.this, mRootView);
        }
        String nuDocID = bundle.getString("id");
        initViewModel(nuDocID);
        updateLeftPannel();
        initClickListeren();
        updateRightPannel(nuDocID);
    }

    protected void initViewModel(String nuDocID) {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getNuDoctor().observe(this, data -> {
            doctor = data;
            updateLeftPannel();
        });
        viewModel.notifyNuDoctor(nuDocID);
    }

    private void initClickListeren() {
        doctor_index1.setBackgroundColor(Color.parseColor("#dae7ed"));
        doctor_index1.getPaint().setFakeBoldText(true);
        doctor_index1.setTextColor(getResources().
                getColor(com.cheerslife.lib_common.R.color.libui_text001, null));
        doctor_index1.setOnClickListener(view -> {
            doctor_index1.setBackgroundColor(Color.parseColor("#dae7ed"));
            doctor_index1.getPaint().setFakeBoldText(true);
            doctor_index1.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text001, null));

            doctor_index2.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index2.getPaint().setFakeBoldText(false);
            doctor_index2.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            doctor_index3.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index3.getPaint().setFakeBoldText(false);
            doctor_index3.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            show(0);
        });
        doctor_index2.setOnClickListener(view -> {
            doctor_index2.setBackgroundColor(Color.parseColor("#dae7ed"));
            doctor_index2.getPaint().setFakeBoldText(true);
            doctor_index2.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text001, null));

            doctor_index1.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index1.getPaint().setFakeBoldText(false);
            doctor_index1.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            doctor_index3.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index3.getPaint().setFakeBoldText(false);
            doctor_index3.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            show(1);
        });
        doctor_index3.setOnClickListener(view -> {
            doctor_index3.setBackgroundColor(Color.parseColor("#dae7ed"));
            doctor_index3.getPaint().setFakeBoldText(true);
            doctor_index3.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text001, null));

            doctor_index1.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index1.getPaint().setFakeBoldText(false);
            doctor_index1.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            doctor_index2.setBackgroundColor(Color.parseColor("#00000000"));
            doctor_index2.getPaint().setFakeBoldText(false);
            doctor_index2.setTextColor(getResources().
                    getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
            show(2);
        });
    }

    private NuDoctor doctor;

    private void updateLeftPannel() {
        if (doctor == null)
            return;
        Glide.with(NuDocInformationPage.this).load(doctor.getHeadUrl() != null ? doctor.getHeadUrl() : "")
                .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                .into(doctor_headurl);
        doctor_name.setText(doctor.getName() != null ? doctor.getName() : "");
        doctor_position.setText(doctor.getPosition() != null ? doctor.getPosition() : "");
    }


    @BindView(R2.id.fragment_nudoc)
    FrameLayout fragment_nudoc;
    Object[] page = new Object[3];

    private void updateRightPannel(String id) {
        FragmentManager frm = getChildFragmentManager();
        FragmentTransaction transaction = frm.beginTransaction();
        DoctorInfoFragment fra1 = new DoctorInfoFragment();
        page[0] = fra1;
        Bundle bundle = new Bundle();
        bundle.putString("id", id);
        fra1.setArguments(bundle);
        PatientPlanFragment fra2 = new PatientPlanFragment();
        page[1] = fra2;
        Bundle bundle2 = new Bundle();
        bundle2.putString("dutygroupid", id);
        bundle2.putString("docid", id);
        fra2.setArguments(bundle2);
        NurseArrangeFragment fra3 = new NurseArrangeFragment();
        page[2] = fra3;

        transaction.add(R.id.fragment_nudoc, fra3);
        transaction.add(R.id.fragment_nudoc, fra2);
        transaction.add(R.id.fragment_nudoc, fra1);
        transaction.commit();
    }

    private void show(int index) {
        FragmentManager frm = getChildFragmentManager();
        FragmentTransaction transaction = frm.beginTransaction();
        transaction.hide((Fragment) page[0]);
        transaction.hide((Fragment) page[1]);
        transaction.hide((Fragment) page[2]);
        transaction.show((Fragment) page[index]);
        transaction.commit();
    }

}
