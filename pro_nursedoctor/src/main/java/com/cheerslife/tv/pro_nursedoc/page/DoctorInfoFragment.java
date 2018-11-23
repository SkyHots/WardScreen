package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Author:rent
 * date:2018/11/21
 * des:
 */
public class DoctorInfoFragment extends Fragment {
    View mRoot;
    Unbinder mBinder;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mRoot = inflater.inflate(R.layout.nudoc_docinfor_fragment, container, false);
        Bundle bundle = getArguments();
        String id = bundle.getString("id");
        mBinder = ButterKnife.bind(this, mRoot);
        initViewModel(id);
        return mRoot;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mBinder != null)
            mBinder.unbind();
    }

    protected void initViewModel(String nuDocID) {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getNuDoctor().observe(this, this::updateView);
        viewModel.notifyNuDoctor(nuDocID);
    }

    @BindView(R2.id.docinfo_content_name)
    TextView docinfo_content_name;
    @BindView(R2.id.docinfo_content_office)
    TextView docinfo_content_office;
    @BindView(R2.id.docinfo_content_sex)
    TextView docinfo_content_sex;
    @BindView(R2.id.docinfo_content_pos)
    TextView docinfo_content_pos;
    @BindView(R2.id.docinfo_content_borth)
    TextView docinfo_content_borth;
    @BindView(R2.id.docinfo_content_worktime)
    TextView docinfo_content_worktime;
    @BindView(R2.id.docinfo_content_work)
    TextView docinfo_content_work;
    @BindView(R2.id.docinfo_content_nation)
    TextView docinfo_content_nation;
    @BindView(R2.id.docinfo_content_edu)
    TextView docinfo_content_edu;
    @BindView(R2.id.docinfo_content_level)
    TextView docinfo_content_level;

    private void updateView(NuDoctor nuDoctor) {
        docinfo_content_name.setText(nuDoctor.getName());
        docinfo_content_office.setText(nuDoctor.getOfficeName());
        docinfo_content_sex.setText(nuDoctor.getSex());
        docinfo_content_pos.setText(nuDoctor.getPosition());
        docinfo_content_borth.setText(nuDoctor.getBorth());
        docinfo_content_worktime.setText(nuDoctor.getJobDate());

        docinfo_content_work.setText(nuDoctor.getWork());
        docinfo_content_nation.setText(nuDoctor.getNation());
        docinfo_content_edu.setText(nuDoctor.getEducation());
        docinfo_content_level.setText(nuDoctor.getLevel());

    }

}
