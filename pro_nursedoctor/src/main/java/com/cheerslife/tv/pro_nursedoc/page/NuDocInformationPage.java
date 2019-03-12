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

    private Integer UUID;

    @Override
    protected void initWidget() {
        Bundle bundle = getArguments();
        if (bundle == null)
            return;
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NuDocInformationPage.this, mRootView);
        }
        UUID = bundle.getInt("uuid");

        initViewModel();
        updateLeftPannel(bundle.getString("head"), bundle.getString("name"),
                bundle.getString("pos"));
        initClickListeren();
        updateRightPannel();
        if (bundle.get("showindex") != null) {
            if (bundle.getInt("showindex") == 2)
                TextClickListeren(doctor_index3, doctor_index1, doctor_index2, 2);
            else if (bundle.getInt("showindex") == 1)
                TextClickListeren(doctor_index2, doctor_index1, doctor_index3, 1);
            else
                TextClickListeren(doctor_index1, doctor_index2, doctor_index3, 0);

        }
    }

    protected void initViewModel() {

    }

    private void initClickListeren() {
        doctor_index1.setBackgroundColor(Color.parseColor("#dae7ed"));
        doctor_index1.getPaint().setFakeBoldText(true);
        doctor_index1.setTextColor(getResources().
                getColor(com.cheerslife.lib_common.R.color.libui_text001, null));
        doctor_index1.setOnClickListener(view -> {
            TextClickListeren(doctor_index1, doctor_index2, doctor_index3, 0);
        });
        doctor_index2.setOnClickListener(view -> {
            TextClickListeren(doctor_index2, doctor_index1, doctor_index3, 1);
        });
        doctor_index3.setOnClickListener(view -> {
            TextClickListeren(doctor_index3, doctor_index1, doctor_index2, 2);
        });
    }

    private void TextClickListeren(TextView ChooseText, TextView NotChoose1, TextView NotChoose2, int index) {
        ChooseText.setBackgroundColor(Color.parseColor("#dae7ed"));
        ChooseText.getPaint().setFakeBoldText(true);
        ChooseText.setTextColor(getResources().
                getColor(com.cheerslife.lib_common.R.color.libui_text001, null));

        NotChoose1.setBackgroundColor(Color.parseColor("#00000000"));
        NotChoose1.getPaint().setFakeBoldText(false);
        NotChoose1.setTextColor(getResources().
                getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
        NotChoose2.setBackgroundColor(Color.parseColor("#00000000"));
        NotChoose2.getPaint().setFakeBoldText(false);
        NotChoose2.setTextColor(getResources().
                getColor(com.cheerslife.lib_common.R.color.libui_text002, null));
        show(index);
    }

    private void updateLeftPannel(String head, String name, String pos) {
        Glide.with(NuDocInformationPage.this).load(head)
                .apply(new RequestOptions()
                        .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                .into(doctor_headurl);
        doctor_name.setText(name);
        doctor_position.setText(pos);
    }


    @BindView(R2.id.fragment_nudoc)
    FrameLayout fragment_nudoc;
    Object[] page = new Object[3];

    private void updateRightPannel() {
        FragmentManager frm = getChildFragmentManager();
        FragmentTransaction transaction = frm.beginTransaction();
        DoctorInfoFragment fra1 = new DoctorInfoFragment();
        page[0] = fra1;
        Bundle bundle = new Bundle();
        bundle.putInt("UUID", UUID);
        fra1.setArguments(bundle);
        PatientPlanFragment fra2 = new PatientPlanFragment();
        page[1] = fra2;
        Bundle bundle2 = new Bundle();
        bundle2.putInt("UUID", UUID);
        fra2.setArguments(bundle2);
        NurseArrangeFragment fra3 = new NurseArrangeFragment();
        Bundle bundle3 = new Bundle();
        bundle3.putInt("UUID", UUID);
        fra3.setArguments(bundle3);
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
