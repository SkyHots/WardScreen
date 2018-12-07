package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.pojos.NurseDetail;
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
    private int UUID;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mRoot = inflater.inflate(R.layout.nudoc_docinfor_fragment, container, false);
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");
        mBinder = ButterKnife.bind(this, mRoot);
        initViewModel();
        return mRoot;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mBinder != null)
            mBinder.unbind();
    }


    protected void initViewModel() {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getDetaildLiveData(UUID).observe(this, this::updateView);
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

    private void updateView(NurseDetail nuDoctor) {
        docinfo_content_name.setText(nuDoctor.nurse.getName());
        docinfo_content_office.setText(nuDoctor.officeName);
        docinfo_content_sex.setText(nuDoctor.nurse.getGender());
        docinfo_content_pos.setText(nuDoctor.nurse.getPosition());
        docinfo_content_borth.setText(nuDoctor.getBirthday());
        docinfo_content_worktime.setText(nuDoctor.getVocationalTime());

        docinfo_content_work.setText(nuDoctor.nurse.getStaffType());
        docinfo_content_nation.setText(nuDoctor.nurse.getNation());
        docinfo_content_edu.setText(" ");
        docinfo_content_level.setText(nuDoctor.nurse.getLevel());

    }

}
