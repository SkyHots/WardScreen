package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.tv.pro_nursedoc.NuDocPageKey;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.pojos.Group;
import com.cheerslife.tv.pro_nursedoc.view.GroupMenuLinear;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/11/20
 * des:
 */
public class NuDocPage extends HeadPage {
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        if (viewModel.nurseList != null)
            viewModel.nurseList.removeObservers(this);
        if (viewModel.getGroupLiveData(null) != null)
            viewModel.getGroupLiveData(null).removeObservers(this);
    }

    @BindView(R2.id.fragment_nudoc_recyc)
    RecyclerView fragment_nudoc_recyc;
    @BindView(R2.id.fragment_nudoc_dutycontainer)
    LinearLayout fragment_nudoc_dutycontainer;

    @Override
    protected int getLayoutId() {
        return R.layout.nudoc_fragment_home;
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NuDocPage.this, mRootView);
        }
        initViewModel();
        initDefaultwidget();
        updateRecycle();
        updateDutyView();
        updateFilter();
    }

    protected void initViewModel() {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);
        viewModel.nurseList.observe(this, p_nurses -> {
            mNurseList = p_nurses;
            short[] shorts = getNumByFilt();
            int count = home_recycle_filter.getChildCount();
            for (int in = 0; in < count; in++) {
                View view1 = home_recycle_filter.getChildAt(in);
                if (view1 instanceof TextView) {
                    String con = null;
                    if (in / 2 == 0)
                        con = getResources().getString(R.string.nudoc_all) + " ";
                    else if (in / 2 == 1)
                        con = getResources().getString(R.string.nudoc_director) + " ";
                    else if (in / 2 == 2)
                        con = getResources().getString(R.string.nudoc_dupdirector) + " ";
                    else if (in / 2 == 3)
                        con = getResources().getString(R.string.nudoc_charge) + " ";
                    else if (in / 2 == 4)
                        con = getResources().getString(R.string.nudoc_n0) + " ";
                    else if (in / 2 == 5)
                        con = getResources().getString(R.string.nudoc_n1) + " ";
                    else if (in / 2 == 6)
                        con = getResources().getString(R.string.nudoc_n2) + " ";
                    else if (in / 2 == 7)
                        con = getResources().getString(R.string.nudoc_n3) + " ";
                    else if (in / 2 == 8)
                        con = getResources().getString(R.string.nudoc_n4) + " ";
                    else if (in / 2 == 9)
                        con = getResources().getString(R.string.nudoc_n5) + " ";
                    String text = con + String.valueOf(shorts[in / 2]) + "人";
                    short start = (short) con.length();
                    SpannableString spannableString = new SpannableString(text);
                    spannableString.setSpan(new ForegroundColorSpan(Color.parseColor("#999999")),
                            start, text.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                    spannableString.setSpan(new RelativeSizeSpan(0.8f), start, text.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                    ((TextView) view1).setText(spannableString);
                    if (view1.getTag() != null) {
                        updateFiltData((TextView) view1);
                    }
                }
            }
        });
        viewModel.getGroupLiveData(null).observe(this, group -> {
            dutyGroups.clear();
            dutyGroups.addAll(group);
            updateDutyView();
        });
    }

    /****责任组数据***/
    @NonNull
    private List<Group> dutyGroups = Lists.newArrayList();

    private void updateDutyView() {
        if (dutyGroups.isEmpty()) {
            fragment_nudoc_dutycontainer.removeAllViews();
//            ((ViewGroup) fragment_nudoc_dutycontainer.getParent()).setVisibility(View.INVISIBLE);
            TextView textView = new TextView(getContext());
            textView.setText("暂无分组信息");
            textView.setTextSize(16);
            textView.setTextColor(getResources().getColor(R.color.libui_Black, null));
            fragment_nudoc_dutycontainer.addView(textView);
        } else {
            fragment_nudoc_dutycontainer.removeAllViews();
            ((ViewGroup) fragment_nudoc_dutycontainer.getParent()).setVisibility(View.VISIBLE);
            for (int i = 0; i < dutyGroups.size(); i++) {
                GroupMenuLinear groupMenuLinear = (GroupMenuLinear) NuDocPage.this.mInflater.inflate(R.layout.nudoc_fragment_dutyitem, fragment_nudoc_dutycontainer, false);
                groupMenuLinear.setDuty(dutyGroups.get(i));
                if (i != 0) {
                    groupMenuLinear.setTitleBg(R.color.libui_106);
                }
                fragment_nudoc_dutycontainer.addView(groupMenuLinear);
            }
        }
    }


    /****主页面数据***/
    @NonNull
    private List<P_Nurse> mNurseList = Lists.newArrayList();
    @NonNull
    private List<P_Nurse> mNurseList_Filter = Lists.newArrayList();
    RecycleItemAdapter eduFileItemAdapter;

    private void updateRecycle() {
        if (eduFileItemAdapter == null || fragment_nudoc_recyc.getAdapter() == null) {
            eduFileItemAdapter = new RecycleItemAdapter();
            fragment_nudoc_recyc.setAdapter(eduFileItemAdapter);
            setRecycleColumn();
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
            View view = NuDocPage.this.mInflater.inflate(R.layout.nudoc_fragment_recycleitem, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            ImageView img = viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_img);
            P_Nurse nuDoctor = mNurseList_Filter.get(i);
            Glide.with(NuDocPage.this).load(nuDoctor.getWorkPhoto())
                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                    .into(img);

            ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_name)).setText(nuDoctor.getName());
            ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_level)).setText(nuDoctor.getPosition() + " " +
                    "" + nuDoctor.getLevel());
            if ("护士长".equalsIgnoreCase(nuDoctor.getName())) {
                viewHolder.itemView.setBackground(getResources().getDrawable(R.drawable.nudoc_shape_mainitem_bg_orrange,
                        null));
                ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_name)).
                        setTextColor(getResources().getColor(R.color.libui_White, null));
                ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_level)).
                        setTextColor(getResources().getColor(R.color.libui_White, null));
            } else if ("实习护士".equalsIgnoreCase(nuDoctor.getName())) {
                int end = nuDoctor.getPosition().length();
                SpannableString spannableString = new SpannableString(nuDoctor.getPosition() + " " +
                        "" + nuDoctor.getLevel());
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_White, null))
                        , 0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_level)).setText(spannableString);
            }
            int end = nuDoctor.getPosition().length();
            SpannableString spannableString = new SpannableString(nuDoctor.getPosition() + " " +
                    "" + nuDoctor.getLevel());
            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text003, null))
                    , 0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_level)).setText(spannableString);

            viewHolder.itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putInt("uuid", nuDoctor.getUUID());
                bundle.putString("head", nuDoctor.getWorkPhoto());
                bundle.putString("name", nuDoctor.getName());
                bundle.putString("pos", nuDoctor.getPosition());
                UIService.getInstance().postPage(NuDocPageKey.NuDocInformationPage, bundle);
            });
        }

        @Override
        public int getItemCount() {
            return mNurseList_Filter.size();
        }
    }


    @BindView(R2.id.home_recycle_filter)
    LinearLayout home_recycle_filter;

    private void updateFilter() {
        int count = home_recycle_filter.getChildCount();
        for (int index = 0; index < count; index++) {
            View view = home_recycle_filter.getChildAt(index);
            if (view instanceof TextView) {
                int finalIndex = index;
                view.setOnClickListener(v -> {
                    TextView textView = (TextView) v;
                    if (textView.getTag() != null)
                        return;
                    textView.setBackground(getResources().getDrawable(R.drawable.libcom_home_filter, null));
                    textView.setTextColor(getResources().getColor(R.color.libui_102, null));
                    textView.setTag(finalIndex + "");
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

    private void updateFiltData(TextView textView) {
        mNurseList_Filter.clear();
        if ("0".equals(textView.getTag())) {
            mNurseList_Filter.addAll(mNurseList);
        } else if ("2".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_director).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("4".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_dupdirector).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("6".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_charge).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("8".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n0).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("10".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n1).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("12".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n2).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("14".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n3).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("16".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n4).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        } else if ("18".equals(textView.getTag())) {
            for (P_Nurse nurse : mNurseList) {
                if (getResources().getString(R.string.nudoc_n5).equalsIgnoreCase(nurse.getLevel()))
                    mNurseList_Filter.add(nurse);
            }
        }
        updateRecycle();
    }


    private short[] getNumByFilt() {
        short[] shorts = new short[10];
        shorts[0] = (short) mNurseList.size();
        for (P_Nurse nurse : mNurseList) {
            if (getResources().getString(R.string.nudoc_director).equalsIgnoreCase(nurse.getLevel())) {
                shorts[1]++;
            } else if (getResources().getString(R.string.nudoc_dupdirector).equalsIgnoreCase(nurse.getLevel())) {
                shorts[2]++;
            } else if (getResources().getString(R.string.nudoc_charge).equalsIgnoreCase(nurse.getLevel())) {
                shorts[3]++;
            } else if (getResources().getString(R.string.nudoc_n0).equalsIgnoreCase(nurse.getLevel())) {
                shorts[4]++;
            } else if (getResources().getString(R.string.nudoc_n1).equalsIgnoreCase(nurse.getLevel())) {
                shorts[5]++;
            } else if (getResources().getString(R.string.nudoc_n2).equalsIgnoreCase(nurse.getLevel())) {
                shorts[6]++;
            } else if (getResources().getString(R.string.nudoc_n3).equalsIgnoreCase(nurse.getLevel())) {
                shorts[7]++;
            } else if (getResources().getString(R.string.nudoc_n4).equalsIgnoreCase(nurse.getLevel())) {
                shorts[8]++;
            } else if (getResources().getString(R.string.nudoc_n5).equalsIgnoreCase(nurse.getLevel())) {
                shorts[9]++;
            }
        }
        return shorts;
    }


    private void setRecycleColumn() {
        if (dutyGroups.isEmpty()) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 9);
            fragment_nudoc_recyc.setLayoutManager(gridLayoutManager);
            fragment_nudoc_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 5);
                    int index = parent.getChildAdapterPosition(view);
                    if (index % 9 != 0)
                        outRect.left = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 3);
                    if (index % 9 != 8)
                        outRect.right = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 3);
                }
            });
        } else {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 9);
            fragment_nudoc_recyc.setLayoutManager(gridLayoutManager);
            fragment_nudoc_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 5);
                    int index = parent.getChildAdapterPosition(view);
                    if (index % 9 != 0)
                        outRect.left = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 3);
                    if (index % 9 != 8)
                        outRect.right = DisplayUtils.dip2px(NuDocPage.this.getActivity(), 3);
                }
            });
        }
    }
}
