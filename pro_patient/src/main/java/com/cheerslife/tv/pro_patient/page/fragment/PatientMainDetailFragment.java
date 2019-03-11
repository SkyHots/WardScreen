package com.cheerslife.tv.pro_patient.page.fragment;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.Resources;
import android.graphics.Outline;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.page.PatientDetailPage;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;

import org.w3c.dom.Text;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.RealmResults;
import io.realm.Sort;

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
            updateNurseItemEvent(patientDetail);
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
        one_diagnose.setText(str(R.string.pat_diagnose) + P_FindOfficeConfig.FindOfficeConfigString(P_FindOfficeConfig.OFFICECONFIG.PATIENTDETAIPAGE,
                mPatient.getDiagnosis()));
        one_inhosnum.setText(str(R.string.pat_inhosnum) + mPatient.getInHosID());
        one_inhostimes.setText(str(R.string.pat_inhostimes) + mPatient.getInHosTimes());
        if (mPatient.getEnterHospitalDate() != null)
            one_inhosdata.setText(str(R.string.pat_inhosdata) + TimeUtils.dateFormat(mPatient.getEnterHospitalDate(),
                    TimeUtils.SDF_DATE));
        else
            one_inhosdata.setText(str(R.string.pat_inhosdata) + "无");

        one_inofficedata.setText(str(R.string.pat_inofficedata) + TimeUtils.dateFormat(mPatient.getInHosDate(),
                TimeUtils.SDF_DATE));

        if (patient.cost != null) {
            one_iphone.setText(str(R.string.pat_phone) + patient.cost.getContactPhone());
            one_healcaretype.setText(str(R.string.pat_healcaretype) + patient.cost.getMedicalInsuranceType());
            one_precost.setText(str(R.string.pat_precost) + patient.cost.getPrepaymentAmount()+"元");
            one_totalcost.setText(str(R.string.pat_totalcost) + patient.cost.getTotalConsumeAmount()+"元");
            one_leftcost.setText(str(R.string.pat_leftcost) + patient.cost.getBalanceAmount()+"元");
        }

    }

    /**
     * 护理评估/状态
     */
    @BindView(R2.id.main_grid_event)
    GridLayout main_grid_event;

    @BindView(R2.id.patient_deyail_allergy)
    LinearLayout patient_deyail_allergy;

    private void updateNurseItemEvent(PatientDetail patient) {
        if (patient == null || patient.patient == null) {
            return;
        }
        main_grid_event.removeAllViews();
        patient_deyail_allergy.removeAllViews();
        for (P_PatientEvent event : setmIcons(patient.patient)) {
            LinearLayout linearLayout = (LinearLayout) FindView(R.layout.pat_patient_detail_event, main_grid_event);
            IconTextView eventicon = (IconTextView) linearLayout.findViewById(R.id.pat_patient_event_icon);
            eventicon.setText(event.getIcon());
            int n1 = event.getGrade() == null ? 0 : event.getGrade().length();
            String str = event.getContent();// +  (event.getGrade() == null ?"":(" "+event.getGrade()));

            SpannableString spannableString = new SpannableString(str);
            spannableString.setSpan(new RelativeSizeSpan(1f), 0, str.length() - n1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new RelativeSizeSpan(1.6f), str.length() - n1, str.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_102, null)), str.length() - n1, str.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            TextView eventname = (TextView) linearLayout.findViewById(R.id.pat_patient_event_name);
            eventname.setText(spannableString);
            //添加过敏信息
            if ("过敏".equals(event.getEventName())) {
                LinearLayout linearLayoutdevent = (LinearLayout) FindView(R.layout.pat_patient_detial_allerayevent, patient_deyail_allergy);
                TextView allergy = (TextView) linearLayoutdevent.findViewById(R.id.pat_patient_event_alleray);
                allergy.setText(event.getEventName());
                patient_deyail_allergy.addView(linearLayoutdevent);
                View view = (View) linearLayoutdevent.findViewById(R.id.pat_patienthead_circle);
                //添加颜色
                if (patient_deyail_allergy.getChildCount() % 2 == 0)
                    view.setBackground(getResources().getDrawable(R.drawable.pat_patienthead_circle_blue, null));
                else {
                    if (patient_deyail_allergy.getChildCount() % 3 == 0) {
                        view.setBackground(getResources().getDrawable(R.drawable.pat_patienthead_circle_yellow, null));
                    } else {
                        view.setBackground(getResources().getDrawable(R.drawable.pat_patienthead_circle_red, null));
                    }
                }
            }
            main_grid_event.addView(linearLayout);
        }

    }

    private RealmResults<P_PatientEvent> setmIcons(P_Patient patient) {

        RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosTimes", patient.getInHosTimes())
                .equalTo("isNew", true)
                .equalTo("OfficeID", Plat.OFFICEID)
                .notEqualTo("icon", "-1")
                .distinct("content")
                .sort("order", Sort.ASCENDING).findAll();
        // patientEvents.get(1)
        return patientEvents;
    }

    private View FindView(int id, ViewGroup gridLayout) {
        LayoutInflater layoutInflater = LayoutInflater.from(this.getContext());
        return layoutInflater.inflate(id, gridLayout, false);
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
                        String str = "";
                        String itemName = "";
                        String peroidName = "";
                        StringBuilder peroidTask = new StringBuilder();
                        if (items.itemSub.getOwners().get(0).isImportantShow()) {
                            itemName = items.itemSub.getOwners().get(0).getItemName();
                            peroidName = items.itemSub.getPeriodName();
                            for (P_NurseItemRecordDetail itemRecordDetail : items.itemRecordDetail) {
                                if (StringUtils.isNotBlank(itemRecordDetail.getDetailContent())) {
                                    peroidTask.append(itemRecordDetail.getDetailContent().replace("\n", "") + "\n");
                                }
                            }
                            str = itemName + "\n" + peroidName + "\n" + (peroidTask.length() > 0 ? peroidTask.substring(0, peroidTask.length() - 1) : "");
                        } else {
                            peroidName = items.itemSub.getPeriodName();
                            for (P_NurseItemRecordDetail itemRecordDetail : items.itemRecordDetail) {
                                if (StringUtils.isNotBlank(itemRecordDetail.getDetailContent())) {
                                    peroidTask.append(itemRecordDetail.getDetailContent().replace("\n", "") + "\n");
                                }
                            }
                            str = peroidName + "\n" + (peroidTask.length() > 0 ? peroidTask.substring(0, peroidTask.length() - 1) : "");
                        }
                        SpannableString spannableString = new SpannableString(str);
                        if (itemName.length() > 0) {
                            spannableString.setSpan(new RelativeSizeSpan(2.0f), 0, itemName.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.pat_nurse_items_color, null)), 0, itemName.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                        }
                        if (peroidName.length() > 0) {
                            spannableString.setSpan(new RelativeSizeSpan(1.7f), itemName.length() == 0 ? 0 : itemName.length() + 1, str.length() - peroidTask.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.pat_nurse_items_color, null)), itemName.length(), str.length() - peroidTask.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                        }
                        if (peroidTask.length() > 0) {
                            spannableString.setSpan(new RelativeSizeSpan(1.0f), str.length() - peroidTask.length(), str.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
//                            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_102, null)), str.length() - peroidTask.length(), str.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                        }
                        textView.setText(spannableString);
                    } else {
                        C_Patient.PlanPatietTempItem items = c_patient.itemTemp.get(position - c_patient.items.size());
                        String name = items.tempItem.getFrequencyName();
                        textView.setText(name);
                    }
                    return view;
                }
            };
            main_linear_three_listview.setAdapter(adapter);
        } else {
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
