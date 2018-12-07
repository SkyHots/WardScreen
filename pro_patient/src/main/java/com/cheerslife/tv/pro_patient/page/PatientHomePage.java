package com.cheerslife.tv.pro_patient.page;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_patient.PatientPageKey;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.pojos.PatientInfo;
import com.cheerslife.tv.pro_patient.pojos.PatientListItem;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.DisplayUtils;
import com.google.common.collect.Lists;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;

/**
 * Author:rent
 * date:2018/11/24
 * des:
 */
public class PatientHomePage extends HeadPage {
    @Override
    protected int getLayoutId() {
        return R.layout.pat_fragment_home;
    }

    @Override
    protected void initWidget() {
        super.initDefaultwidget();
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(PatientHomePage.this, mRootView);
        }
        head_page_pnlmain.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_White, null));
        initViewModel();
    }


    protected void initViewModel() {
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getPatients().observe(this, new Observer<List<PatientListItem>>() {
            @Override
            public void onChanged(@Nullable List<PatientListItem> patientInfos) {
            }
        });

    }


    /****主页面数据***/
    @BindView(R2.id.home_recycle)
    RecyclerView home_recycle;
    @NonNull
    private List<PatientInfo> mPatients = Lists.newArrayList();
    RecycleItemAdapter recycleItemAdapter;

    private void updateRecycle() {
        if (recycleItemAdapter == null || home_recycle.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 10);
            home_recycle.setLayoutManager(gridLayoutManager);
            recycleItemAdapter = new RecycleItemAdapter();
            home_recycle.setAdapter(recycleItemAdapter);
            home_recycle.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(PatientHomePage.this.getActivity(), 5);
                    int index = parent.getChildAdapterPosition(view);
                    if (index % 10 != 0)
                        outRect.left = DisplayUtils.dip2px(PatientHomePage.this.getActivity(), 3);
                    if (index % 10 != 9)
                        outRect.right = DisplayUtils.dip2px(PatientHomePage.this.getActivity(), 3);

                }
            });
        } else {
            recycleItemAdapter.notifyDataSetChanged();
        }
    }


    class RecycleItemAdapter extends RecyclerView.Adapter {
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView patientitem_num, patientitem_name, patientitem_age, patientitem_desc,
                    patientitem_iot, patientitem_type, patientitem_doc;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                patientitem_num = itemView.findViewById(R.id.patientitem_num);
                patientitem_name = itemView.findViewById(R.id.patientitem_name);
                patientitem_desc = itemView.findViewById(R.id.patientitem_desc);
                patientitem_iot = itemView.findViewById(R.id.patientitem_iot);
                patientitem_type = itemView.findViewById(R.id.patientitem_type);


                patientitem_age = itemView.findViewById(R.id.patientitem_age);
                patientitem_doc = itemView.findViewById(R.id.patientitem_doc);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = PatientHomePage.this.mInflater.inflate(R.layout.pat_patientitem_head, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            PatientInfo info = mPatients.get(i);
            ViewHolder holder = (ViewHolder) viewHolder;
            holder.patientitem_num.setText(String.valueOf(info.NO));
            holder.patientitem_name.setText(info.name);
            holder.patientitem_desc.setText(info.desc);
            holder.patientitem_iot.setText(info.LOT_Risk);
            holder.patientitem_type.setText(info.MedicalType);

            StringBuilder buidler = new StringBuilder();
            buidler.append(String.valueOf(info.age));
            int ageEnd = buidler.length();
            buidler.append(" ");
            int sexStart = buidler.length();
            buidler.append(info.sex);
            int sexEnd = buidler.length();
            buidler.append("    ");
            int idStart = buidler.length();
            buidler.append(info.patID);
            int idEnd = buidler.length();

            SpannableString spannableString = new SpannableString(buidler.toString());
            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_text003)),
                    idStart, idEnd, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new RelativeSizeSpan(0.9f),
                    idStart, idEnd, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            holder.patientitem_age.setText(spannableString);
            StringBuilder builder1 = new StringBuilder(info.docNmae);
            int end = builder1.length();
            builder1.append(" ").append(info.docTime);
            SpannableString spannableString1 = new SpannableString(builder1.toString());
            spannableString1.setSpan(new RelativeSizeSpan(1.3f), 0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            holder.patientitem_doc.setText(spannableString1);

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    UIService.getInstance().postPage(PatientPageKey.PatientDetailPage);
                }
            });
        }

        @Override
        public int getItemCount() {
            return mPatients.size();
        }
    }

}
