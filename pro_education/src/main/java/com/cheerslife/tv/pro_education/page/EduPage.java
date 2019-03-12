package com.cheerslife.tv.pro_education.page;

import android.arch.lifecycle.ViewModelProviders;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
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
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_education.EduPageKey;
import com.cheerslife.tv.pro_education.R;
import com.cheerslife.tv.pro_education.R2;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.tv.pro_education.view.HotEduLinear;
import com.cheerslife.tv.pro_education.viewmodel.EduFileViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.tencent.smtt.sdk.QbSdk;
import com.tencent.smtt.sdk.TbsListener;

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
        initViewModel();
        initDefaultwidget();
        updateRecycle();
        updateHotListView();
        //hotEduFileItem = EduFileItem.test1();
        updateFilter();
    }
    public void initTbsX5() {
        //搜集本地tbs内核信息并上报服务器，服务器返回结果决定使用哪个内核。

        QbSdk.PreInitCallback cb = new QbSdk.PreInitCallback() {

            @Override
            public void onViewInitFinished(boolean arg0) {
                //x5內核初始化完成的回调，为true表示x5内核加载成功，否则表示x5内核加载失败，会自动切换到系统内核。
                if (LogLevel.LOG1)
                    VLog.i(Plat.BuildConfig.INIT_TAG,"5內核初始化完成 onViewInitFinished is  " + arg0);
            }

            @Override
            public void onCoreInitFinished() {
                if (LogLevel.LOG1)
                    VLog.i(Plat.BuildConfig.INIT_TAG,"5內核初始化完成 onCoreInitFinished is  " );
            }
        };
        //x5内核初始化接口
        QbSdk.initX5Environment(Plat.app, cb);
        QbSdk.setTbsListener(new TbsListener() {
            @Override
            public void onDownloadFinish(int i) {
                VLog.i("QbSdk","onDownloadFinish " +i);
            }

            @Override
            public void onInstallFinish(int i) {
                VLog.i("QbSdk","onInstallFinish " +i);
            }

            @Override
            public void onDownloadProgress(int i) {
                VLog.i("QbSdk","onDownloadProgress " +i);
            }
        });
    }

    private void initViewModel() {
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);

        eduFileViewModel.itemMutableLiveData.observe(this, ites -> {
            recycleEduFileItem = ites;
            int count = home_recycle_filter.getChildCount();
            for (int index = 0; index < count; index++) {
                View view = home_recycle_filter.getChildAt(index);
                if (view instanceof TextView && view.getTag() != null) {
                    updateFiltData((TextView) view);
                }
            }

            if (recycleEduFileItem.size() > 0) {
                if (recycleEduFileItem.size() <= 10) {
                    hotEduFileItem = recycleEduFileItem;
                } else {
                    hotEduFileItem = recycleEduFileItem.subList(0, 10);
                }
            } else {
                hotEduFileItem.clear();
            }
            updateHotListView();
        });


//        eduFileViewModel.getHotData().observe(this, eduFileItems -> {
//            hotEduFileItem = eduFileItems;
//            updateHotListView();
//        });
    }

    /**
     * HotListView
     */
    @NonNull
    private List<EducationItem> hotEduFileItem = Lists.newArrayList();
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
                my.upDate = view.findViewById(R.id.edu_recycle_item_UpDate);
                my.preview = view.findViewById(R.id.edu_recycle_item_viewnum);
                my.praise = view.findViewById(R.id.edu_recycle_item_praise);
            } else {
                view = EduPage.this.mInflater.inflate(R.layout.edu_fragment_single_item, parent, false);
                my.num = view.findViewById(R.id.single_num);
                my.title = view.findViewById(R.id.single_name);
                my.upDate = view.findViewById(R.id.single_docname);
            }
            setValue(hotEduFileItem.get(position), my, position);
            view.setOnClickListener(v -> {
//                bundle.putString("id", hotEduFileItem.get(position).getEducationID());
//                UIService.getInstance().postPage(EduPageKey.EduOfficeShowPage, bundle);
                EducationItem educationItem = hotEduFileItem.get(position);
                startEduDetailPage(educationItem);
            });
            return view;
        }

        private void setValue(EducationItem eduFileItem, MyView my, int pos) {
            my.num.setText(String.valueOf(pos + 1));
            my.title.setText(eduFileItem.getTitle());
            my.upDate.setText(eduFileItem.getEducationScope());
            if (pos <= 2) {
                my.upDate.setText(TimeUtils.dateFormat(eduFileItem.edu.getCreatetime(), "yyyy.MM.dd"));
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) my.title.getLayoutParams();
                params.width = DisplayUtils.dip2px(getContext(), 110);
                my.title.setLayoutParams(params);
                my.title.setTextSize(11);
//                Glide.with(EduPage.this).load(eduFileItem.getDocImg())
//                        .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
//                        .into(my.docHead);
                Glide.with(EduPage.this).load(eduFileItem.getFileImg())
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default))
                        .into(my.fileImg);
                my.filetype.setText(eduFileItem.iconName());
                LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) my.filetype.getLayoutParams();
                params1.setMargins(params1.getMarginStart(), params1.topMargin, 0, params1.bottomMargin);
                my.filetype.setLayoutParams(params1);
                my.classes.setText(eduFileItem.getClassification()
                        + " " + eduFileItem.getEducationScope());

                my.preview.setText(String.valueOf(eduFileItem.getBrowseTimes()));
                my.praise.setText(String.valueOf(eduFileItem.getPraiseTimes()));
            }
        }

        class MyView {
            TextView num, title, classes, filetype, upDate, preview, praise;
            ImageView fileImg;
        }
    }

    private void startEduDetailPage(EducationItem educationItem) {
        Bundle bundle = new Bundle();
        bundle.putParcelable("eduFileItem", educationItem);
        bundle.putString("id", educationItem.getEducationID());
        switch (educationItem.edu.getFileType()) {
            case "文件":
                UIService.getInstance().postPage(EduPageKey.EduPdfShowPage, bundle);
                break;
            case "视频":
                UIService.getInstance().postPage(EduPageKey.EduVideoShowPage, bundle);
                break;
        }
    }

    /**
     * RecycleView
     */
    @NonNull
    private List<EducationItem> recycleEduFileItem = Lists.newArrayList();
    @NonNull
    private List<EducationItem> recycleEduFileItem_Filter = Lists.newArrayList();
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
            EducationItem eduFileItem = recycleEduFileItem_Filter.get(i);
            Glide.with(EduPage.this).load(eduFileItem.getFileImg())
                    .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).fitCenter())
                    .into(img);
//            Glide.with(EduPage.this).load(eduFileItem.getDocImg())
//                    .apply(new RequestOptions().error(com.cheerslife.lib_common.R.mipmap.lib_com_img_default).fitCenter())
//                    .into(docHead);

            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_name)).setText(eduFileItem.getTitle());
            if (eduFileItem.iconName() != 0)
                ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_typeicon)).setText(eduFileItem.iconName());
            else
                ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_typeicon)).setText("");
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_class)).setText(eduFileItem.getClassification()
                    + " " + eduFileItem.getEducationScope());
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_UpDate)).setText(TimeUtils.dateFormat(eduFileItem.edu.getCreatetime(), "yyyy.MM.dd"));

            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_viewnum)).setText(eduFileItem.edu.getBrowseTimes() + "");
            ((TextView) viewHolder.itemView.findViewById(R.id.edu_recycle_item_praise)).setText(eduFileItem.edu.getPraiseTimes() + "");
            viewHolder.itemView.setOnClickListener(v -> startEduDetailPage(eduFileItem));
        }

        @Override
        public int getItemCount() {
            return recycleEduFileItem_Filter.size();
        }
    }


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
                            textView1.setTextColor(getResources().getColor(R.color.libui_text004, null));
                            textView1.setTag(null);
                        }
                    }
                    updateFiltData(textView);
                });
            }
        }
    }

    private void updateFiltData(TextView textView) {
        Resources resources = getResources();
        recycleEduFileItem_Filter.clear();
        if (resources.getString(R.string.edu_filter_all).equalsIgnoreCase((String) textView.getText())) {
            recycleEduFileItem_Filter.addAll(recycleEduFileItem);
        } else if (resources.getString(R.string.edu_filter_doc).equalsIgnoreCase((String) textView.getText())) {
            for (EducationItem item : recycleEduFileItem) {
                if (item.isDoc())
                    recycleEduFileItem_Filter.add(item);
            }
        } else if (resources.getString(R.string.edu_filter_ppt).equalsIgnoreCase((String) textView.getText())) {
            for (EducationItem item : recycleEduFileItem) {
                if (item.isPPT())
                    recycleEduFileItem_Filter.add(item);
            }
        } else if (resources.getString(R.string.edu_filter_pdf).equalsIgnoreCase((String) textView.getText())) {
            for (EducationItem item : recycleEduFileItem) {
                if (item.isPdf())
                    recycleEduFileItem_Filter.add(item);
            }
        } else if (resources.getString(R.string.edu_filter_video).equalsIgnoreCase((String) textView.getText())) {
            for (EducationItem item : recycleEduFileItem) {
                if (item.isMp4())
                    recycleEduFileItem_Filter.add(item);
            }
        }
        updateRecycle();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EduFileViewModel eduFileViewModel = ViewModelProviders.of(getActivity()).get(EduFileViewModel.class);
        if (eduFileViewModel != null)
            eduFileViewModel.itemMutableLiveData.removeObservers(this);
    }
}
