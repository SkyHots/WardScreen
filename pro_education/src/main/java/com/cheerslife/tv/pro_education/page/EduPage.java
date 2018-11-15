package com.cheerslife.tv.pro_education.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.BitmapImageViewTarget;
import com.bumptech.glide.request.target.ImageViewTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EduFileItem;
import com.cheerslife.tv.pro_education.viewmodel.EduFileViewModel;
import com.cheerslife.utils.api.DisplayUtils;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/11/13
 * des:
 */
public class EduPage extends HeadPage {
    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }

    @BindView(R2.id.fragment_education_recyc)
    RecyclerView fragment_home_recyc;

    @Override
    protected int getLayoutId() {
        return R.layout.edu_fragment_home;
    }

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(EduPage.this, mRootView);
        }
        super.initWidget();
        initViewModel();
        initDefaultwidget();
        updateRecycle();
    }

    private void initViewModel() {
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);

        eduFileViewModel.getMainData().observe(this, eduFileItems -> {
            secNurseItems = eduFileItems;
            updateRecycle();
        });

        eduFileViewModel.getHotData().observe(this, eduFileItems -> {

        });
    }

    /**
     * RecycleView
     */
    @NonNull
    private List<EduFileItem> secNurseItems = Lists.newArrayList();
    EduFileItemAdapter eduFileItemAdapter;

    private void updateRecycle() {
        if (eduFileItemAdapter == null || fragment_home_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 5);
            fragment_home_recyc.setLayoutManager(gridLayoutManager);
            eduFileItemAdapter = new EduFileItemAdapter();
            fragment_home_recyc.setAdapter(eduFileItemAdapter);
            fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(EduPage.this.mActivity, 5);
                    int index = parent.getChildAdapterPosition(view);
                    if (index % 5 != 0)
                        outRect.left = DisplayUtils.dip2px(EduPage.this.mActivity, 3);
                    if (index % 5 != 4)
                        outRect.right = DisplayUtils.dip2px(EduPage.this.mActivity, 3);
                }
            });
        } else {
            eduFileItemAdapter.notifyDataSetChanged();
        }
    }

    class EduFileItemAdapter extends RecyclerView.Adapter {

        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = EduPage.this.mInflater.inflate(R.layout.edu_fragment_mainitem, viewGroup, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            ImageView img = viewHolder.itemView.findViewById(R.id.edu_recycle_item_img);
            ImageView docHead = viewHolder.itemView.findViewById(R.id.edu_recycle_item_dochead);
            EduFileItem eduFileItem = secNurseItems.get(i);
            Glide.with(EduPage.this).load(eduFileItem.getFileImgUrl())
                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                    .into(docHead);
            Glide.with(EduPage.this).load(eduFileItem.getFileImgUrl())
                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                    .into(img);


            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_name)).setText(eduFileItem.getName());
            int iconres = 0;
            if (eduFileItem.getFileType() == 0) {
                iconres = com.cheerslife.ui.R.string.libui_doc;
            } else if (eduFileItem.getFileType() == 1) {
                iconres = com.cheerslife.ui.R.string.libui_ppt;
            } else if (eduFileItem.getFileType() == 2) {
                iconres = com.cheerslife.ui.R.string.libui_pdf;
            } else if (eduFileItem.getFileType() == 3) {
                iconres = com.cheerslife.ui.R.string.libui_vide0;
            }
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_typeicon)).setText(iconres);
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_class)).setText(eduFileItem.getEduClass()
                    + " " + eduFileItem.getEduSubClass());
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_docname)).setText(eduFileItem.getDoctorName());

            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_viewnum)).setText(eduFileItem.getBrowseTimes() + "");
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_praise)).setText(eduFileItem.getPraiseTimes() + "");


        }

        @Override
        public int getItemCount() {
            return secNurseItems.size();
        }
    }

    private void updateListView() {

    }
}
