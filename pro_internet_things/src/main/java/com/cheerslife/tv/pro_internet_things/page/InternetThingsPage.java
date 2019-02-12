package com.cheerslife.tv.pro_internet_things.page;

import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.tv.pro_internet_things.R;
import com.cheerslife.tv.pro_internet_things.R2;
import com.cheerslife.tv.pro_internet_things.adapter.BindPatientAdapter;
import com.cheerslife.tv.pro_internet_things.adapter.PatientAdapter;
import com.cheerslife.tv.pro_internet_things.viewmodel.InternetThingsViewModel;
import com.cheerslife.tv.pro_internet_things.views.SingleCheckLayout;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

public class InternetThingsPage extends HeadPage {
    @BindView(R2.id.check_group)
    SingleCheckLayout checkGroup;
    @BindView(R2.id.patient_list)
    RecyclerView patientList;
    Unbinder unbinder;

    private BindPatientAdapter adapter;
    private InternetThingsViewModel viewModel;

    @Override
    protected int getLayoutId() {
        return R.layout.things_internet_things_page;
    }

    @Override
    protected void initWidget() {
        initDefaultwidget();
        initPatientList();
        initListener();
        initViewModel();
    }

    private void initListener() {
        checkGroup.setOnCheckedChangeListener((group, checkedId) -> viewModel.onCheckChanged(checkedId));
    }

    private void initViewModel() {
        if (getActivity() == null) {
            Log.w(TAG, "initViewModel: the activity is null, return");
            return;
        }
        viewModel = ViewModelProviders.of(getActivity()).get(InternetThingsViewModel.class);
        viewModel.patientData.observe(this, patients -> {
            bindPatients.clear();
            if (patients != null)
                bindPatients.addAll(patients);
            adapter.notifyDataSetChanged();
            checkGroup.check(R.id.filter_all);
        });
    }

    List<P_BindPatient> bindPatients = new ArrayList<>();

    private void initPatientList() {
        patientList.setLayoutManager(new StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL));
        adapter = new BindPatientAdapter(bindPatients);
        patientList.setAdapter(adapter);
//        patientList.setAdapter(new PatientAdapter());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // TODO: inflate a fragment view
        View rootView = super.onCreateView(inflater, container, savedInstanceState);
        unbinder = ButterKnife.bind(this, rootView);
        return rootView;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }
}
