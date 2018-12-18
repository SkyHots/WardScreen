package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.Resources;
import android.graphics.Outline;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.page.PatientDetailPage;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/12/14
 * des:
 */
public class PatientMainDetailFragment extends BaseFragment {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(PatientUUID).removeObservers(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.pat_patient_detail_main;
    }

    private int PatientUUID;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(PatientMainDetailFragment.this, mRootView);
        }
        Bundle bundle = getArguments();
        PatientUUID = bundle.getInt("UUID");
        initView();
        initViewModel();
    }

    private void initViewModel() {
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getDetaildLiveData(PatientUUID).observe(this, patientDetail -> {
            updateOneLinear(patientDetail);
            updateNurseItem(patientDetail);
        });
    }

    @BindView(R2.id.main_linear_one)
    LinearLayout main_linear_one;
    @BindView(R2.id.main_linear_two)
    LinearLayout main_linear_two;
    @BindView(R2.id.main_linear_three)
    LinearLayout main_linear_three;
    @BindView(R2.id.main_linear_four)
    LinearLayout main_linear_four;
    @BindView(R2.id.main_linear_five)
    LinearLayout main_linear_five;

    private void initView() {
        int px = DisplayUtils.dip2px(getContext(), 4);
        ViewOutlineProvider viewOutlineProvider = new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
//                outline.setRoundRect(0, 0, view.getWidth() , view.getHeight(), 2);
            }
        };
        main_linear_one.setElevation(px);
        main_linear_one.setOutlineProvider(viewOutlineProvider);
        main_linear_two.setElevation(px);
        main_linear_two.setOutlineProvider(viewOutlineProvider);
        main_linear_three.setElevation(px);
        main_linear_three.setOutlineProvider(viewOutlineProvider);
        main_linear_four.setElevation(px);
        main_linear_four.setOutlineProvider(viewOutlineProvider);
        main_linear_five.setElevation(px);
        main_linear_five.setOutlineProvider(viewOutlineProvider);
    }


    /**
     * 刷新基本信息
     */
    private P_Patient mPatient;

    @BindView(R2.id.one_diagnose)
    TextView one_diagnose;
    @BindView(R2.id.one_inhosnum)
    TextView one_inhosnum;
    @BindView(R2.id.one_inhostimes)
    TextView one_inhostimes;
    @BindView(R2.id.one_inhosdata)
    TextView one_inhosdata;
    @BindView(R2.id.one_inofficedata)
    TextView one_inofficedata;
    @BindView(R2.id.one_iphone)
    TextView one_iphone;
    @BindView(R2.id.one_healcaretype)
    TextView one_healcaretype;
    @BindView(R2.id.one_precost)
    TextView one_precost;
    @BindView(R2.id.one_totalcost)
    TextView one_totalcost;
    @BindView(R2.id.one_leftcost)
    TextView one_leftcost;

    private void updateOneLinear(PatientDetail patient) {
        if (patient == null || patient.patient == null) {
            main_linear_one.removeAllViews();
            return;
        }
        mPatient = patient.patient;
        one_diagnose.setText(str(R.string.pat_diagnose) + mPatient.getDiagnosis());
        one_inhosnum.setText(str(R.string.pat_inhosnum) + mPatient.getInHosID());
        one_inhostimes.setText(str(R.string.pat_inhostimes) + mPatient.getInHosTimes());
        one_inhosdata.setText(str(R.string.pat_inhosdata) + TimeUtils.dateFormat(mPatient.getEnterHospitalDate(),
                TimeUtils.SDF_DATE));
        one_inofficedata.setText(str(R.string.pat_inofficedata) + TimeUtils.dateFormat(mPatient.getInHosDate(),
                TimeUtils.SDF_DATE));

        if (patient.cost != null) {
            one_iphone.setText(str(R.string.pat_phone) + patient.cost.getContactPhone());
            one_healcaretype.setText(str(R.string.pat_healcaretype) + patient.cost.getMedicalInsuranceType());
            one_precost.setText(str(R.string.pat_precost) + patient.cost.getPrepaymentAmount());
            one_totalcost.setText(str(R.string.pat_totalcost) + patient.cost.getTotalConsumeAmount());
            one_leftcost.setText(str(R.string.pat_leftcost) + patient.cost.getBalanceAmount());
        }

    }


    /**
     * 护理项目
     */
    C_Patient c_patient;
    @BindView(R2.id.main_linear_three_listview)
    ListView main_linear_three_listview;
    BaseAdapter adapter;

    private void updateNurseItem(PatientDetail detail) {
        if (detail == null || detail.patientItem == null) {
            return;
        }
        c_patient = detail.patientItem;
        if (adapter == null && main_linear_three_listview.getAdapter() == null) {
            adapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    List<C_Patient.PlanPatientItem> planPatientItems = c_patient.items;
                    List<C_Patient.PlanPatietTempItem> tempItems = c_patient.itemTemp;
                    return planPatientItems.size() + tempItems.size();
                }

                @Override
                public Object getItem(int position) {
                    return null;
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = mInflater.inflate(R.layout.pat_patient_nursedetail, parent, false);
                    TextView textView = view.findViewById(R.id.nursedetail_listview);
                    if (position < c_patient.items.size()) {
                        C_Patient.PlanPatientItem items = c_patient.items.get(position);
                        if (items.itemSub.getOwners().get(0).isImportantShow()) {
                            String itemName = items.itemSub.getOwners().get(0).getItemName();
                            String peroidName = items.itemSub.getPeriodName();
                            textView.setText(itemName + "/n" + peroidName);
                        } else {
                            String peroidName = items.itemSub.getPeriodName();
                            textView.setText(peroidName);
                        }
                    } else {
                        C_Patient.PlanPatietTempItem items = c_patient.itemTemp.get(position);
                        String name = items.tempItemSub.getOwners().get(0).getFrequencyName();
                        textView.setText(name);
                    }
                    return view;
                }
            };
        }else{
            adapter.notifyDataSetChanged();
        }
    }


    Resources resources;

    private String str(int strid) {
        if (resources == null)
            resources = getResources();
        return resources.getString(strid);
    }
}
