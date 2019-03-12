package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.format.DateUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.view.RoundImageView;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_nursedoc.NuDocPageKey;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.pojos.Patient;
import com.cheerslife.tv.pro_nursedoc.pojos.Plan;
import com.cheerslife.tv.pro_nursedoc.view.PatientMenuLinear;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import java.text.ParseException;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Author:rent
 * date:2018/11/21
 * des:
 */
public class PatientPlanFragment extends BaseFragment {
    Unbinder mBinder;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getPlanLiveDate(UUID).removeObservers(this);
        if (mBinder != null)
            mBinder.unbind();
    }

    private int UUID;

    @Override
    protected void initWidget() {
        Bundle bundle = getArguments();
        UUID = bundle.getInt("UUID");
        mBinder = ButterKnife.bind(this, mRootView);
        initViewModel();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.nudoc_patient_fragment;
    }

    Plan plan;

    protected void initViewModel() {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.getPlanLiveDate(UUID).observe(this, plan1 -> {
            plan = plan1;
            updateHeadView();
            updateRecycel();
        });
    }


    @BindView(R2.id.patient_fragment_dutygroup)
    TextView patient_fragment_dutygroup;

    @BindView(R2.id.patient_fragment_grouphead)
    LinearLayout patient_fragment_grouphead;
    @BindView(R2.id.patient_fragment_patientsatus)
    TextView patient_fragment_patientsatus;

    private void updateHeadView() {
        if (plan == null)
            return;
        patient_fragment_dutygroup.setText(plan.getGroupName());
        short total = plan.getTotal();
        short todayin = plan.getItemSize(getResources().getString(R.string.nudoc_todayin_filter));
        short todayout = plan.getItemSize(getResources().getString(R.string.nudoc_todayout_filter));
        short todayopt = plan.getItemSize(getResources().getString(R.string.nudoc_todayopt_filter));
        StringBuilder builder = new StringBuilder();
        builder.append(getResources().getString(R.string.nudoc_bendtotal) + " ")
                .append(total + "人    ")
                .append(getResources().getString(R.string.nudoc_todayin) + " ")
                .append(todayin + "人    ")
                .append(getResources().getString(R.string.nudoc_todayout) + " ")
                .append(todayout + "人     ")
                .append(getResources().getString(R.string.nudoc_todayopt) + " ")
                .append(todayopt + "人       ");
        SpannableString span = new SpannableString(builder);
        span.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_White)),
                8,
                8 + String.valueOf(total + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        span.setSpan(new RelativeSizeSpan(1.4f),
                8,
                8 + String.valueOf(total + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);

        span.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_White)),
                builder.indexOf(getResources().getString(R.string.nudoc_todayin)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayin)) + 6 + String.valueOf(todayin + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        span.setSpan(new RelativeSizeSpan(1.4f),
                builder.indexOf(getResources().getString(R.string.nudoc_todayin)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayin)) + 6 + String.valueOf(todayin + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);

        span.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_White, null)),
                builder.indexOf(getResources().getString(R.string.nudoc_todayout)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayout)) + 6 + String.valueOf(todayout + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        span.setSpan(new RelativeSizeSpan(1.4f),
                builder.indexOf(getResources().getString(R.string.nudoc_todayout)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayout)) + 6 + String.valueOf(todayout + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);

        span.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_White, null)),
                builder.indexOf(getResources().getString(R.string.nudoc_todayopt)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayopt)) + 6 + String.valueOf(todayopt + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        span.setSpan(new RelativeSizeSpan(1.4f),
                builder.indexOf(getResources().getString(R.string.nudoc_todayopt)) + 6,
                builder.indexOf(getResources().getString(R.string.nudoc_todayopt)) + 6 + String.valueOf(todayopt + "").length(),
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        patient_fragment_patientsatus.setText(span);


        List<P_Nurse> doctorList = plan.nurses;
        patient_fragment_grouphead.removeAllViews();
        if (doctorList != null && doctorList.size() > 0) {
            for (P_Nurse doctor : doctorList) {
                FrameLayout frameLayout= (FrameLayout) mInflater.inflate(R.layout.nudoc_roundimg, patient_fragment_grouphead, false);
                RoundImageView imageView=(RoundImageView)frameLayout.findViewById(R.id.nudoc_group_nurse_image);
                Glide.with(PatientPlanFragment.this).load(doctor.getWorkPhoto())
                        .apply(new RequestOptions()
                                .placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(imageView);
                IconTextView iconTextView=(IconTextView)frameLayout.findViewById(R.id.nudoc_group_nurse_head);
                if(doctor.auxSub!=null)
                {
                    iconTextView.setVisibility(View.VISIBLE);
                }
                else {
                    iconTextView.setVisibility(View.GONE);
                }
                patient_fragment_grouphead.addView(frameLayout);
            }
        }
    }


    @BindView(R2.id.patient_fragment_recyclevew)
    RecyclerView patient_fragment_recyclevew;


    /****瀑布流***/

    private List<C_Patient> mPatient = Lists.newArrayList();
    @NonNull
    PatientPlanFragment.RecycleItemAdapter eduFileItemAdapter;

    private void updateRecycel() {
        mPatient = plan.patients;
        if (eduFileItemAdapter == null || patient_fragment_recyclevew.getAdapter() == null) {
            StaggeredGridLayoutManager recyclerViewLayoutManager =
                    new StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL);
            recyclerViewLayoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
            patient_fragment_recyclevew.setLayoutManager(recyclerViewLayoutManager);
            eduFileItemAdapter = new PatientPlanFragment.RecycleItemAdapter();
            patient_fragment_recyclevew.setAdapter(eduFileItemAdapter);

            patient_fragment_recyclevew.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(PatientPlanFragment.this.getActivity(), 5);
                    outRect.left = DisplayUtils.dip2px(PatientPlanFragment.this.getActivity(), 3);
                    outRect.right = DisplayUtils.dip2px(PatientPlanFragment.this.getActivity(), 3);

                }
            });
        } else {
            eduFileItemAdapter.notifyDataSetChanged();
        }
    }

    class RecycleItemAdapter extends RecyclerView.Adapter {
        class ViewHolder extends RecyclerView.ViewHolder {
            ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = PatientPlanFragment.this.mInflater.inflate(R.layout.nudoc_patient_menulinear, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            PatientMenuLinear patientMenuLinear = (PatientMenuLinear) viewHolder.itemView;
            patientMenuLinear.setValue(mPatient.get(i));
        }

        @Override
        public int getItemCount() {
            return mPatient.size();
        }
    }

}
