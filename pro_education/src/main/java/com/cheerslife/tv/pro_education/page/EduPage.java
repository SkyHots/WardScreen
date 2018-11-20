package com.cheerslife.tv.pro_education.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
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
import com.cheerslife.tv.pro_education.EduPageKey;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EduFileItem;
import com.cheerslife.tv.pro_education.view.HotEduLinear;
import com.cheerslife.tv.pro_education.viewmodel.EduFileViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.DisplayUtils;
import com.fasterxml.jackson.databind.node.POJONode;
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

    @BindView(R2.id.fragment_education_hotlinear)
    HotEduLinear fragment_education_hotlinear;

    @BindView(R2.id.menu_content_listview)
    ListView menu_content_listview;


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
        updateHotListView();
    }

    private void initViewModel() {
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);

        eduFileViewModel.getMainData().observe(this, eduFileItems -> {
            recycleEduFileItem = eduFileItems;
            updateRecycle();
        });

        eduFileViewModel.getHotData().observe(this, eduFileItems -> {
            hotEduFileItem = eduFileItems;
            updateHotListView();
        });
    }

    /**
     * HotListView
     */
    @NonNull
    private List<EduFileItem> hotEduFileItem = Lists.newArrayList();
    private HotListAdapter hotListAdapter;

    private void updateHotListView() {
        if (hotListAdapter == null || menu_content_listview.getAdapter() == null) {
            hotListAdapter = new HotListAdapter();
            menu_content_listview.setAdapter(hotListAdapter);
        } else {
            hotListAdapter.notifyDataSetChanged();
        }
    }

    class HotListAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return hotEduFileItem.size();
        }

        @Override
        public Object getItem(int position) {
            return hotEduFileItem.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = null;
            MyView my = new MyView();
            if (position < 3) {
                view = EduPage.this.mInflater.inflate(R.layout.edu_fragment_single_item_top, parent, false);
                my.fileImg = view.findViewById(R.id.single_item_img);
                my.num = view.findViewById(R.id.single_item_num_tv);
                my.title = view.findViewById(R.id.edu_recycle_item_name);
                my.filetype = view.findViewById(R.id.edu_recycle_item_typeicon);
                my.classes = view.findViewById(R.id.edu_recycle_item_class);
                my.docHead = view.findViewById(R.id.edu_recycle_item_dochead);
                my.docname = view.findViewById(R.id.edu_recycle_item_docname);
                my.preview = view.findViewById(R.id.edu_recycle_item_viewnum);
                my.praise = view.findViewById(R.id.edu_recycle_item_praise);
            } else {
                view = EduPage.this.mInflater.inflate(R.layout.edu_fragment_single_item, parent, false);
                my.num = view.findViewById(R.id.single_num);
                my.title = view.findViewById(R.id.single_name);
                my.docname = view.findViewById(R.id.single_docname);
            }
            setValue(hotEduFileItem.get(position), my, position);
            view.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putString("id", hotEduFileItem.get(position).getID());
                UIService.getInstance().postPage(EduPageKey.EduOfficeShowPage, bundle);
            });
            return view;
        }

        private void setValue(EduFileItem eduFileItem, MyView my, int pos) {
            my.num.setText(String.valueOf(pos));
            my.title.setText(eduFileItem.getName());
            my.docname.setText(eduFileItem.getDoctorName());
            if (pos <= 2) {
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) my.title.getLayoutParams();
                params.width = DisplayUtils.dip2px(getContext(), 110);
                my.title.setLayoutParams(params);
                my.title.setTextSize(11);
                Glide.with(EduPage.this).load(eduFileItem.getFileImgUrl())
                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(my.docHead);
                Glide.with(EduPage.this).load(eduFileItem.getFileImgUrl())
                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                        .into(my.fileImg);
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
                my.filetype.setText(iconres);
                LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) my.filetype.getLayoutParams();
                params1.setMargins(params1.getMarginStart(), params1.topMargin, 0, params1.bottomMargin);
                my.filetype.setLayoutParams(params1);
                my.classes.setText(eduFileItem.getEduClass()
                        + " " + eduFileItem.getEduSubClass());
                my.preview.setText(String.valueOf(eduFileItem.getBrowseTimes()));
                my.praise.setText(String.valueOf(eduFileItem.getPraiseTimes()));
            }
        }

        class MyView {
            TextView num, title, classes, filetype, docname, preview, praise;
            ImageView fileImg, docHead;
        }
    }

    /**
     * RecycleView
     */
    @NonNull
    private List<EduFileItem> recycleEduFileItem = Lists.newArrayList();
    EduFileItemAdapter eduFileItemAdapter;

    private void updateRecycle() {
        if (eduFileItemAdapter == null || fragment_home_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 5);
            fragment_home_recyc.setLayoutManager(gridLayoutManager);
            eduFileItemAdapter = new EduFileItemAdapter(new OnItemClickListener() {
                @Override
                public void onItemClick(View view, EduFileItem itemData) {

                }

                @Override
                public void onItemLongClick(View view) {

                }
            });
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
        OnItemClickListener onItemClickListener;

        EduFileItemAdapter(OnItemClickListener listeren) {
            onItemClickListener = listeren;
        }

        class ViewHolder extends RecyclerView.ViewHolder {

            ViewHolder(@NonNull View itemView) {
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
            EduFileItem eduFileItem = recycleEduFileItem.get(i);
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
            viewHolder.itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putString("id", eduFileItem.getID());
                UIService.getInstance().postPage(EduPageKey.EduOfficeShowPage, bundle);
            });
        }

        @Override
        public int getItemCount() {
            return recycleEduFileItem.size();
        }
    }


    /**
     * 点击接口声明
     */
    public interface OnItemClickListener {
        void onItemClick(View view, EduFileItem itemData);

        void onItemLongClick(View view);
    }
}
