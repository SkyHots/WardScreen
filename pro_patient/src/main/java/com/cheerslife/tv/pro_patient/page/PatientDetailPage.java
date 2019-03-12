package com.cheerslife.tv.pro_patient.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.page.fragment.NurseItemRecordFragment;
import com.cheerslife.tv.pro_patient.page.fragment.PatientDocAdviceFragment;
import com.cheerslife.tv.pro_patient.page.fragment.PatientMainDetailFragment;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.utils.StringUtils;

import org.w3c.dom.Text;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindInt;
import butterknife.BindView;
import butterknife.ButterKnife;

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
        int id = bundle.getInt("patientID");
        if (id == 0)
            return;
        UUID = id;
        updatePannel();
        initViewModel();
        initClickListeren();
        updateRightPannel();
    }

    int UUID;
    PatientDetail detail;

    protected void initViewModel() {
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID).observe(this, patientDetail -> {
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
    @BindView(R2.id.patientdetail_head_diet)
    TextView patientdetail_head_diet;
    @BindView(R2.id.doctor_index1)
    TextView doctor_index1;
    @BindView(R2.id.doctor_index2)
    TextView doctor_index2;
    @BindView(R2.id.doctor_index3)
    TextView doctor_index3;
    @BindView(R2.id.patientdetail_head_beddoc_name)
    TextView patientdetail_head_beddoc_name;
    @BindView(R2.id.patientdetail_head_bednurse_linear)
    LinearLayout patientdetail_head_bednurse_linear;
    @BindView(R2.id.patientdetail_head_bednurse)
    TextView patientdetail_head_bednurse;

    private void updatePannel() {
        if (detail == null) return;
        patientdetail_bed.setText(detail.getBedText(getContext()));
        patientdetail_name.setText(detail.getNameAndSex(getContext()));
        patientdetail_head_ruzhi.setText(detail.getRuzhi(getContext()));
        patientdetail_head_level.setText(detail.getLevel(getContext()));
        patientdetail_head_status.setText(detail.getSick(getContext()));
        patientdetail_head_beddoc_name.setText(detail.patient.getDoctor());
        patientdetail_head_diet.setText(detail.getFoodStatus(null));
        patientdetail_head_bednurse_linear.removeAllViews();
        List<P_Nurse> nurses = detail.patient.getNurse();
        if (nurses != null && nurses.size() > 0) {
            patientdetail_head_bednurse.setText(R.string.pat_bedburse);
            for (P_Nurse nurse : nurses) {
                LinearLayout layout = (LinearLayout) PatientDetailPage.this.mInflater.inflate(R.layout.pat_patientdetail_page_nursebeditem,
                        patientdetail_head_bednurse_linear, false);
                Glide.with(PatientDetailPage.this).load(nurse.getWorkPhoto())
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into((RoundImageView) layout.findViewById(R.id.patientdetail_head_bedNurse_head));
                TextView nameText = layout.findViewById(R.id.patientdetail_head_bedNurse_name);
                nameText.setText(nurse.getName());
                patientdetail_head_bednurse_linear.addView(layout);
            }
        } else {
            patientdetail_head_bednurse.setText(R.string.pat_bedburse_null);
        }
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

    Object[] page = new Object[3];

    private void updateRightPannel() {
        FragmentManager frm = getChildFragmentManager();
        FragmentTransaction transaction = frm.beginTransaction();
        PatientMainDetailFragment fra1 = new PatientMainDetailFragment();
        page[0] = fra1;
        Bundle bundle = new Bundle();
        bundle.putInt("UUID", UUID);
        fra1.setArguments(bundle);
        PatientDocAdviceFragment fra2 = new PatientDocAdviceFragment();
        page[1] = fra2;
        Bundle bundle2 = new Bundle();
        bundle2.putInt("UUID", UUID);
        fra2.setArguments(bundle2);
        NurseItemRecordFragment fra3 = new NurseItemRecordFragment();
        Bundle bundle3 = new Bundle();
        bundle3.putInt("UUID", UUID);
        fra3.setArguments(bundle3);
        page[2] = fra3;

        transaction.add(R.id.fragment_nudoc, fra3).hide(fra3);
        transaction.add(R.id.fragment_nudoc, fra2).hide(fra2);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(UUID)
                .removeObservers(this);
    }
}
