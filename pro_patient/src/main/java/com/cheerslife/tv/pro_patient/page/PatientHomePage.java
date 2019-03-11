package com.cheerslife.tv.pro_patient.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_patient.PatientPageKey;
import com.cheerslife.tv.pro_patient.R;
import com.cheerslife.tv.pro_patient.R2;
import com.cheerslife.tv.pro_patient.pojos.BedPatientListItem;
import com.cheerslife.tv.pro_patient.viewmodel.PatientViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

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
        updateRecycle();
        updateFilter();
    }


    protected void initViewModel() {
        PatientViewModel viewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        viewModel.getPatients().observe(this, patientInfos -> {
            mPatients = patientInfos;
            mPatients.sort((o1, o2) -> {
                P_Bed bed1 = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", o1.bedNo)
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                P_Bed bed2 = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", o2.bedNo)
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                return P_BedSort.sort2Bed(bed1, bed2);
            });
            int count = home_recycle_filter.getChildCount();
            for (int in = 0; in < count; in++) {
                View view1 = home_recycle_filter.getChildAt(in);
                if (view1 instanceof TextView && view1.getTag() != null) {
                    updateFiltData((TextView) view1);
                    break;
                }
            }
        });

    }


    /****主页面数据***/
    @BindView(R2.id.home_recycle)
    RecyclerView home_recycle;
    @NonNull
    private List<BedPatientListItem> mPatients = Lists.newArrayList();
    private List<BedPatientListItem> mPatientsFilter = Lists.newArrayList();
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
                    patientitem_iot, patientitem_type, patientitem_doc, patientitem_statue, patientitem_arrearage;
            GridLayout patientitem_gridcontent;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                patientitem_num = itemView.findViewById(R.id.patientitem_num);
                patientitem_name = itemView.findViewById(R.id.patientitem_name);
                patientitem_desc = itemView.findViewById(R.id.patientitem_desc);
                patientitem_gridcontent = itemView.findViewById(R.id.patientitem_gridcontent);
                patientitem_iot = itemView.findViewById(R.id.patientitem_iot);
                patientitem_type = itemView.findViewById(R.id.patientitem_type);
                patientitem_arrearage = itemView.findViewById(R.id.patientitem_arrearage);


                patientitem_age = itemView.findViewById(R.id.patientitem_age);
                patientitem_doc = itemView.findViewById(R.id.patientitem_doc);
                patientitem_statue = itemView.findViewById(R.id.patientitem_statue);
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
            BedPatientListItem info = mPatientsFilter.get(i);
            ViewHolder holder = (ViewHolder) viewHolder;
            if (info.bedNo != null && StringUtils.isContainChinese(info.bedNo)) {
                holder.patientitem_num.setTextSize(11);
            }
            holder.patientitem_num.setText(info.bedNo);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setCornerRadii(new float[]{DisplayUtils.dip2px(getContext(), 3),
                    DisplayUtils.dip2px(getContext(), 3), 0, 0, 0, 0, 0, 0});


            if (info.isEmptyBed) {//如果是空床返回
                holder.patientitem_name.setText("");
                holder.patientitem_desc.setText("");
                holder.patientitem_gridcontent.removeAllViews();
                holder.patientitem_iot.setText("");
                holder.patientitem_arrearage.setVisibility(View.GONE);
                holder.patientitem_type.setText("");
                holder.patientitem_age.setText("");
                holder.patientitem_doc.setText("");
                holder.patientitem_statue.setText("");
                holder.itemView.setOnClickListener(null);
                gradientDrawable.setColor(PatientHomePage.this.getResources().getColor(R.color.libui_text06, null));
                holder.patientitem_num.setBackground(gradientDrawable);
                return;
            } else {
                if (StringUtils.isNotBlank(info.bgColor)) {
                    gradientDrawable.setColor(Color.parseColor(info.bgColor));
                } else {
                    gradientDrawable.setColor(PatientHomePage.this.getResources().getColor(R.color.libui_102, null));
                }
            }
            holder.patientitem_num.setBackground(gradientDrawable);
            holder.patientitem_name.setText(info.patName);

            holder.patientitem_desc.setText(P_FindOfficeConfig.FindOfficeConfigString(P_FindOfficeConfig.OFFICECONFIG.PATIENTLISTPAGE,
                    info.desc));
            holder.patientitem_gridcontent.removeAllViews();
            if (info.eventList != null) {
                for (P_PatientEvent event : info.eventList) {
                    IconTextView iconTextView = (IconTextView) PatientHomePage.this.mInflater.inflate(R.layout.pat_patientitem_event_item, holder.patientitem_gridcontent, false);
                    iconTextView.setText(event.getIcon());
                    holder.patientitem_gridcontent.addView(iconTextView);
                    iconTextView.setOnClickListener(view -> {
                        for (int index = 0; index < holder.patientitem_gridcontent.getChildCount(); index++) {
                            IconTextView textview = (IconTextView) holder.patientitem_gridcontent.getChildAt(index);
                            if (view != textview) {
                                textview.setTextColor(Color.parseColor("#636363"));
                            } else {
                                holder.patientitem_iot.setText(event.getContent());
                                textview.setTextColor(PatientHomePage.this.getContext().getColor(R.color.libui_104));
                            }
                        }
                    });
                }
            }
            holder.patientitem_iot.setText("");
            holder.patientitem_type.setText(info.costDes != null ? info.costDes : " ");
            //判断是否是欠费
            if (info.cost != null && info.cost.getBalanceAmount() < 0) {
                holder.patientitem_arrearage.setVisibility(View.VISIBLE);
            } else {
                holder.patientitem_arrearage.setVisibility(View.GONE);
            }
            StringBuilder buidler = new StringBuilder();
            buidler.append(info.age);
            buidler.append(" ");
            buidler.append(info.sex);
            buidler.append("    ");
            int idStart = buidler.length();
            buidler.append(info.inHosID);
            int idEnd = buidler.length();

            SpannableString spannableString = new SpannableString(buidler.toString());
            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(com.cheerslife.ui.R.color.libui_text003)),
                    idStart, idEnd, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new RelativeSizeSpan(0.9f),
                    idStart, idEnd, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            holder.patientitem_age.setText(spannableString);
            StringBuilder builder1 = new StringBuilder(StringUtils.isNullOrEmpty(info.docName) ? "" : info.docName);
            int end = builder1.length();
            builder1.append("   ").append(info.docTime);
            SpannableString spannableString1 = new SpannableString(builder1.toString());
            spannableString1.setSpan(new RelativeSizeSpan(1.4f), 0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            holder.patientitem_doc.setText(spannableString1);
            if (info.patientStatus != null) {
                if (info.patientStatus.equals("危"))
                    holder.patientitem_statue.setTextColor(getResources().getColor(R.color.pat_patient_plant_statue_wei, null));
                else if (info.patientStatus.equals("重"))
                    holder.patientitem_statue.setTextColor(getResources().getColor(R.color.pat_patient_plant_statue_zhong, null));
                holder.patientitem_statue.setText(info.patientStatus);
            }
            holder.itemView.setOnClickListener(
                    v -> {
                        Bundle bundle = new Bundle();
                        bundle.putInt("patientID", info.UUID);
                        UIService.getInstance().postPage(PatientPageKey.PatientDetailPage, bundle);
                    }
            );
        }

        @Override
        public int getItemCount() {
            return mPatientsFilter.size();
        }
    }


    /***过滤***/
    @BindView(R2.id.home_recycle_filter_all)
    TextView home_recycle_filter_all;
    @BindView(R2.id.home_recycle_filter_new)
    TextView home_recycle_filter_new;
    @BindView(R2.id.home_recycle_filter_nowlive)
    TextView home_recycle_filter_nowlive;
    @BindView(R2.id.home_recycle_filter_heary)
    TextView home_recycle_filter_heary;
    @BindView(R2.id.home_recycle_filter_dang)
    TextView home_recycle_filter_dang;
    @BindView(R2.id.home_recycle_filter_onelevele)
    TextView home_recycle_filter_onelevele;
    @BindView(R2.id.home_recycle_filter_twolevel)
    TextView home_recycle_filter_twolevel;
    @BindView(R2.id.home_recycle_filter_threelevel)
    TextView home_recycle_filter_threelevel;
    @BindView(R2.id.home_recycle_filter_partlevel)
    TextView home_recycle_filter_partlevel;
    @BindView(R2.id.home_recycle_filter_empty)
    TextView home_recycle_filter_empty;
    @BindView(R2.id.home_recycle_filter_opt)
    TextView home_recycle_filter_opt;
    @BindView(R2.id.home_recycle_filter)
    LinearLayout home_recycle_filter;

    private void updateFilter() {
        int count = home_recycle_filter.getChildCount();
        for (int index = 0; index < count; index++) {
            View view = home_recycle_filter.getChildAt(index);
            if (view instanceof TextView) {
                view.setOnClickListener(v -> {
                    TextView textView = (TextView) v;
                    if (textView.getTag() != null)
                        return;
                    textView.setBackground(getResources().getDrawable(R.drawable.libcom_home_filter, null));
                    textView.setTextColor(getResources().getColor(R.color.libui_102, null));
                    textView.setTag(1);
                    for (int in = 0; in < count; in++) {
                        View view1 = home_recycle_filter.getChildAt(in);
                        if (view1 instanceof TextView && view1 != textView) {
                            TextView textView1 = (TextView) view1;
                            textView1.setBackground(null);
                            textView1.setTextColor(getResources().getColor(R.color.libui_text003, null));
                            textView1.setTag(null);
                        }
                    }
                    updateFiltData(textView);
                });
            }
        }
    }

    //    <string name="">全部</string>
//    <string name="">新入</string>
//    <string name="">现住</string>
//    <string name="">病重</string>
//    <string name="">病危</string>
//    <string name="">一级护理</string>
//    <string name="">二级护理</string>
//    <string name="">三级护理</string>
//    <string name="">特级护理</string>
//    <string name="">空床</string>
//    <string name="">手术</string>
    private void updateFiltData(TextView textView) {
        Resources resources = getResources();
        if (resources.getString(R.string.pat_filter_all).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = mPatients;
        } else if (resources.getString(R.string.pat_newlive).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterNew();
        } else if (resources.getString(R.string.pat_nowlive).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filternow();
        } else if (resources.getString(R.string.pat_patlevelheavy).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterHeavy();
        } else if (resources.getString(R.string.pat_patleveldang).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterDange();
        } else if (resources.getString(R.string.pat_onelevel).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterone();
        } else if (resources.getString(R.string.pat_twolevel).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filtertwo();
        } else if (resources.getString(R.string.pat_threelevel).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterThree();
        } else if (resources.getString(R.string.pat_partlevel).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterPart();
        } else if (resources.getString(R.string.pat_emptybed).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterEmpty();
        } else if (resources.getString(R.string.pat_opt).equalsIgnoreCase((String) textView.getText())) {
            mPatientsFilter = filterOpt();
        }
        updateRecycle();
    }

    private List<BedPatientListItem> filterNew() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if (TimeUtils.getFormatTimeString(item.docTime, TimeUtils.SDF_DATE).equalsIgnoreCase(TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE))) {
                listItems.add(item);
            }
        }
        return listItems;
    }

    private List<BedPatientListItem> filternow() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if (StringUtils.isNotBlank(item.patName))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterHeavy() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if (getResources().getString(R.string.pat_patlevelheavy_singl).equals(item.patientStatus))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterDange() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if (getResources().getString(R.string.pat_patleveldang_singl).equalsIgnoreCase(item.patientStatus))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterone() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if ("Ⅰ级护理".equalsIgnoreCase(item.level))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filtertwo() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if ("Ⅱ级护理".equalsIgnoreCase(item.level))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterThree() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if ("Ⅲ级护理".equalsIgnoreCase(item.level))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterPart() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if ("特级护理".equalsIgnoreCase(item.level))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterEmpty() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            if (StringUtils.isNullOrEmpty(item.patName))
                listItems.add(item);
        }
        return listItems;
    }

    private List<BedPatientListItem> filterOpt() {
        List<BedPatientListItem> listItems = Lists.newArrayList();
        for (BedPatientListItem item : mPatients) {
            List<P_PatientEvent> events = item.eventList;
            if (events != null) {
                for (P_PatientEvent event : events) {
                    if (getResources().getString(R.string.pat_opt).equalsIgnoreCase(event.getEventName())) {
                        listItems.add(item);
                        break;
                    }

                }
            }
        }
        return listItems;
    }

}
