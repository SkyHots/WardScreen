package com.cheerslife.pro_patient.page;

import android.arch.lifecycle.ViewModelProvider;
import android.arch.lifecycle.ViewModelProviders;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;
import android.support.v4.view.PagerAdapter;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.MenuTabLayout;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.pro_basemodel.viewmodel.patient.PatientViewModel;
import com.cheerslife.pro_patient.PatientHomeItemView;
import com.cheerslife.pro_patient.R;
import com.cheerslife.pro_patient.R2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.RealmObject;
import io.realm.RealmResults;

/**
 * Author:rent
 * date:2019/3/14
 * des:
 */
public class PatientHomePage extends HeadPage {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        if (viewModel != null)
            viewModel.getPatients().removeObservers(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.pat_home_page;
    }

    @RequiresApi(24)
    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(PatientHomePage.this, mRootView);
        }

        RealmResults<P_GroupBedRelation> bedRelations = Plat.getRealm().where(P_GroupBedRelation.class)
                .equalTo("isNew", true)
                .equalTo("OfficeID", Plat.OFFICEID).findAll();
        Map<String, P_Patient> map = Maps.newHashMap();
        if (bedRelations != null && bedRelations.size() > 0) {
            List<P_GroupBedRelation> bedRelations1 = Plat.getRealm().copyFromRealm(bedRelations);
            Map<String, List<P_GroupBedRelation>> groupBy = bedRelations1.stream()
                    .collect(Collectors.groupingBy(P_GroupBedRelation::getUserGroupID));
            List<P_GroupBedRelation> groupBedRelations = Lists.newArrayList();
            for (List<P_GroupBedRelation> bedRelationList : groupBy.values()) {
                if (bedRelationList.size() > groupBedRelations.size()) {
                    groupBedRelations = bedRelationList;
                }
            }

            for (P_GroupBedRelation bedRelation : groupBedRelations) {
                P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo())
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                if (bed != null) {
                    P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bed.getBedNo()).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    map.put(bed.getBedNo(), patient);
                }
            }
        }
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getPatients().observe(this, patientInfo -> {

        });

    }

    List mPatients = Lists.newArrayList();
    PagerAdapter mPagerAdapter;
    List<PatientHomeItemView> mPatientItemView = new ArrayList<>();

    private void updateFirstData() {
        MenuTabLayout menuTabLayout = mRootView.findViewById(R.id.patient_home_menutab);
        if (mPagerAdapter == null || menuTabLayout.viewPager.getAdapter() == null) {
            for (int i = 0; i < mPatients.size(); i++) {
                mPatientItemView.add(new PatientHomeItemView(getActivity()));
            }
            mPagerAdapter = new ViewPageAdapter();
            menuTabLayout.viewPager.setAdapter(mPagerAdapter);
            menuTabLayout.tablayout.setupWithViewPager(menuTabLayout.viewPager);
        } else {
            int rest = mPatientItemView.size() - mPatients.size();
            if (rest > 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mPatientItemView.remove(mPatientItemView.size() - 1);
                }
            } else if (rest < 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mPatientItemView.add(new PatientHomeItemView(getActivity()));
                }
            }
            mPagerAdapter.notifyDataSetChanged();
        }

    }


    class ViewPageAdapter extends PagerAdapter {

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView(mPatientItemView.get(position));
        }

        // 当要显示的图片可以进行缓存的时候，会调用这个方法进行显示图片的初始化，我们将要显示的ImageView加入到ViewGroup中，然后作为返回值返回即可
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup view, int position) {
//            mNurseMainDataView.get(position).setDataShow(getTreeMap(position, important), nurseItemViewModel);
            view.addView(mPatientItemView.get(position));
            return mPatientItemView.get(position);
        }

        @Override
        public int getCount() {
            return mPatientItemView.size();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object o) {
            return view == o;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            int pos = 0;
//            for (P_NurseItem key : mPatients.keySet()) {
//                if (pos == position) {
//                    return key.getItemName();
//                }
//                pos++;
//            }
            return "标题无";
        }
    }
}
