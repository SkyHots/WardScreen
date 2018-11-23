package com.cheerslife.tv.pro_nursedoc.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.tv.pro_nursedoc.NuDocPageKey;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.tv.pro_nursedoc.R2;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.view.GroupMenuLinear;
import com.cheerslife.tv.pro_nursedoc.viewmodel.NuDocViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.DisplayUtils;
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
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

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
    }

    protected void initViewModel() {
        NuDocViewModel viewModel = ViewModelProviders.of(getActivity()).get(NuDocViewModel.class);

        viewModel.getDoctorData().observe(this, data -> {
            nuDoctors = data;
            updateRecycle();
        });
        viewModel.getDutyGroups().observe(this, data -> {
            dutyGroups = data;
            updateDutyView();
        });
    }

    /****责任组数据***/
    @NonNull
    private List<DutyGroup> dutyGroups = Lists.newArrayList();

    private void updateDutyView() {
        if (dutyGroups.isEmpty()) {
            fragment_nudoc_dutycontainer.removeAllViews();
            ((ViewGroup) fragment_nudoc_dutycontainer.getParent()).setVisibility(View.INVISIBLE);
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
    private List<NuDoctor> nuDoctors = Lists.newArrayList();
    RecycleItemAdapter eduFileItemAdapter;

    private void updateRecycle() {
        if (eduFileItemAdapter == null || fragment_nudoc_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 9);
            fragment_nudoc_recyc.setLayoutManager(gridLayoutManager);
            eduFileItemAdapter = new RecycleItemAdapter();
            fragment_nudoc_recyc.setAdapter(eduFileItemAdapter);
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
            NuDoctor nuDoctor = nuDoctors.get(i);
            Glide.with(NuDocPage.this).load(nuDoctor.getHeadUrl())
                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                    .into(img);

            ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_name)).setText(nuDoctor.getName());
            ((TextView) viewHolder.itemView.findViewById(R.id.nudoc_recycle_item_level)).setText(nuDoctor.getPosition() + " " +
                    "" + nuDoctor.getLevel());
            viewHolder.itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putString("id", nuDoctor.getID());
                UIService.getInstance().postPage(NuDocPageKey.NuDocInformationPage, bundle);
            });
        }

        @Override
        public int getItemCount() {
            return nuDoctors.size();
        }
    }


}
