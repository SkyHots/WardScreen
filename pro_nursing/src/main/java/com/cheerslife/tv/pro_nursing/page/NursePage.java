package com.cheerslife.tv.pro_nursing.page;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.PagerAdapter;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.MenuTabLayout;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.R2;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem123;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.pojos.own.ChangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.DutyDoctor;
import com.cheerslife.tv.pro_nursing.pojos.own.Note;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.view.NurseMainDataView;
import com.cheerslife.tv.pro_nursing.view.NurseMenuCustomLinear;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.ArrayList;
import java.util.List;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public class NursePage extends HeadPage {

    @BindView(R2.id.fragment_home_recyc)
    RecyclerView fragment_home_recyc;

    @Override
    public void onPageInActivated() {
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onPageInActivated ");
        }
    }

    @Override
    public void onPageActivated() {
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " onPageActivated ");
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.nurse_fragment_home_;
    }

    @Override
    protected void initWidget() {
        Bundle bundle = getArguments();
        int index = bundle.getInt("index");

        switch (index) {
            case 1:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_PowderBlue));
                break;
            case 2:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_Purple));
                break;
            case 3:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_Red));
                break;
            case 4:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_RosyBrown));
                break;
            case 5:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_RoyalBlue));
                break;
            case 6:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_SaddleBrown));
                break;
            case 7:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_Salmon));
                break;
            case 8:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_SandyBrown));
                break;
            case 9:
                head_page_titlebar.setBackgroundColor(getResources().getColor(com.cheerslife.ui.R.color.libui_SeaGreen));
                break;
            default:
                break;
        }
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(NursePage.this, mRootView);
        }
        initViewModel();
        initDefaultwidget();
        updateRecycle();
        updateFirstData();
        updateDutyDoc();
        updateChangeBed();
        updateNote();

    }


    private void initViewModel() {
        NurseItemViewModel nurseItemViewModel = ViewModelProviders.of(getActivity()).get(NurseItemViewModel.class);
        nurseItemViewModel.getMainLiveData().observe(this, new Observer<NurseItem>() {
            @Override
            public void onChanged(@Nullable NurseItem nurseItem) {
                important.clear();
                important.putAll(nurseItem.important_data);
                updateFirstData();
            }
        });
//        nurseItemViewModel.getUnMainData().observe(this, nurseItems -> {
//            secNurseItems = nurseItems;
//            updateRecycle();
//        });

//        nurseItemViewModel.getDutyDoctor().observe(NursePage.this, dutyDoc -> {
//            mDutyDoc = dutyDoc;
//            updateDutyDoc();
//        });
//        nurseItemViewModel.getChangeBed().observe(this, changeBeds -> {
//            mBed = changeBeds;
//            updateChangeBed();
//        });
//
//        nurseItemViewModel.getNote().observe(this, notes -> {
//            mNote = notes;
//            updateNote();
//        });
    }


    /**
     * 值班医生
     */
    private List<DutyDoctor> mDutyDoc = new ArrayList<>();
    private BaseAdapter docBaseAdapter;

    private void updateDutyDoc() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_doc);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (docBaseAdapter == null || listView.getAdapter() == null) {
            docBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return mDutyDoc.size();
                }

                @Override
                public Object getItem(int position) {
                    return mDutyDoc.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    //暂时不用Viewholder
                    LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_doc, parent, false);
                    ((TextView) layout.findViewById(R.id.item_doc_name)).setText(mDutyDoc.get(position).getName());
                    ((TextView) layout.findViewById(R.id.item_doc_phone)).setText(mDutyDoc.get(position).getPhone());
                    RoundedCorners roundedCorners = new RoundedCorners(DisplayUtils.dip2px(getActivity(), 12));
                    ImageView img = layout.findViewById(R.id.item_doc_img);
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) img.getLayoutParams();
                    RequestOptions options = RequestOptions.bitmapTransform(roundedCorners).override(DisplayUtils.dip2px(getActivity(), params.width),
                            DisplayUtils.dip2px(getActivity(), params.height));
                    Glide.with(getActivity()).load(R.mipmap.lib_com_mandoctor_default).apply(options).into(img);
                    return layout;
                }
            };

            listView.setAdapter(docBaseAdapter);
        } else {
            docBaseAdapter.notifyDataSetChanged();
        }
    }

    /**
     * 换床
     */
    private List<ChangeBed> mBed = new ArrayList<>();
    private BaseAdapter bedBaseAdapter;

    private void updateChangeBed() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_bed);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (bedBaseAdapter == null || listView.getAdapter() == null) {
            bedBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return mBed.size();
                }

                @Override
                public Object getItem(int position) {
                    return mBed.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    //暂时不用Viewholder
                    LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_bed, null, false);
                    ((TextView) layout.findViewById(R.id.item_bed_oldbed)).setText(mBed.get(position).getOldBed());
                    ((TextView) layout.findViewById(R.id.item_bed_newbed)).setText(mBed.get(position).getNewBed());
                    return layout;
                }
            };

            ((View) listView.getParent()).setPadding(0, 0, 0, 0);
            listView.setDivider(getResources().getDrawable(R.drawable.nurse_listview_divider, null));
            listView.setDividerHeight(DisplayUtils.dip2px(getActivity(), 1));
            listView.setAdapter(bedBaseAdapter);
        } else {
            bedBaseAdapter.notifyDataSetChanged();
        }
    }


    /**
     * 便签
     */
    private List<Note> mNote = new ArrayList<>();

    private BaseAdapter noteBaseAdapter;

    private void updateNote() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_note);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (noteBaseAdapter == null || listView.getAdapter() == null) {
            noteBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    return mNote.size();
                }

                @Override
                public Object getItem(int position) {
                    return mNote.get(position);
                }

                @Override
                public long getItemId(int position) {
                    return position;
                }

                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    //暂时不用Viewholder
                    LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_note, null, false);
                    ((TextView) layout.findViewById(R.id.item_bed_newbed)).setText(mNote.get(position).getName());
                    return layout;
                }
            };

            listView.setAdapter(noteBaseAdapter);
        } else {
            noteBaseAdapter.notifyDataSetChanged();
        }
    }

    /**
     * viewpager 初始化第一项数据区域（重要数据区域）
     */
    @NonNull
    TreeMap<P_NurseItem, LinkedList<NurseItem.NurseItemInterface>> important = Maps.newTreeMap();
    //    private List<NurseItem123> mNurseItem123s = new ArrayList<>();
    PagerAdapter mPagerAdapter;
    List<NurseMainDataView> mNurseMainDataView = new ArrayList<>();

    private void updateFirstData() {
        MenuTabLayout menuTabLayout = mRootView.findViewById(R.id.fragment_home_menutab);
        if (mPagerAdapter == null || menuTabLayout.viewPager.getAdapter() == null) {
            for (int i = 0; i < important.size(); i++) {
                mNurseMainDataView.add(new NurseMainDataView(getActivity()));
            }
            mPagerAdapter = new ViewPageAdapter();
            menuTabLayout.viewPager.setAdapter(mPagerAdapter);
            menuTabLayout.tablayout.setupWithViewPager(menuTabLayout.viewPager);
        } else {
            int rest = Math.abs(mNurseMainDataView.size() - mNurseItems.size());
            if (mNurseMainDataView.size() > mNurseItems.size()) {
                for (int i = 0; i < rest; i++) {
                    mNurseMainDataView.remove(i);
                }
            } else if (mNurseMainDataView.size() < mNurseItems.size()) {
                for (int i = 0; i < rest; i++) {
            int rest = mNurseMainDataView.size() - important.size();
            if (rest > 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mNurseMainDataView.remove(i);
                }
            } else if (rest < 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mNurseMainDataView.add(new NurseMainDataView(getActivity()));
                }
            }
            mPagerAdapter.notifyDataSetChanged();
        }

    }

    class ViewPageAdapter extends PagerAdapter {

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView(mNurseMainDataView.get(position));
        }

        // 当要显示的图片可以进行缓存的时候，会调用这个方法进行显示图片的初始化，我们将要显示的ImageView加入到ViewGroup中，然后作为返回值返回即可
        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup view, int position) {
            mNurseMainDataView.get(position).setDataShow(getTreeMap(position, important));
            view.addView(mNurseMainDataView.get(position));
            return mNurseMainDataView.get(position);
        }

        @Override
        public int getCount() {
            return mNurseMainDataView.size();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object o) {
            return view == o;
        }

        @Override
        public CharSequence getPageTitle(int position) {
            int pos = 0;
            for (P_NurseItem key : important.keySet()) {
                if (pos == position)
                    return key.getItemName();
                pos++;
            }
            return "标题无";
        }
    }


    /**
     * RecycleView
     */
    @NonNull
    private List<NurseSubItem> secNurseItems = new ArrayList<>();
    NurseItemAdapter nurseItemAdapter;

    private void updateRecycle() {
        if (nurseItemAdapter == null || fragment_home_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 6);
            fragment_home_recyc.setLayoutManager(gridLayoutManager);
            nurseItemAdapter = new NurseItemAdapter();
            fragment_home_recyc.setAdapter(nurseItemAdapter);
            fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(NursePage.this.getActivity(), 6);
                    int index = parent.getChildAdapterPosition(view);
                    if (index % 6 != 0)
                        outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
                    if (index % 6 != 5)
                        outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);

                }
            });
        } else {
            nurseItemAdapter.notifyDataSetChanged();
        }
    }

    class NurseItemAdapter extends RecyclerView.Adapter {

        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            View view = NursePage.this.mInflater.inflate(R.layout.nurse_menu_item, viewGroup, false);
            FrameLayout frameLayout = view.findViewById(R.id.menu_item_content);
            frameLayout.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int px = DisplayUtils.dip2px(getContext(), 4);
                    outline.setRoundRect(px, px, view.getWidth() - px, view.getHeight() - 12, 5);
                }
            });
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            LinearLayout layout = (LinearLayout) viewHolder.itemView;
            TextView textView = layout.findViewById(R.id.menu_title_text);
            textView.setText(secNurseItems.get(i).getName());
            textView.setTextColor(Color.parseColor(secNurseItems.get(i).TitleColor));
        }

        @Override
        public int getItemCount() {
            return secNurseItems.size();
        }
    }


    private List getTreeMap(int position, TreeMap<P_NurseItem, LinkedList<NurseItem.NurseItemInterface>> treeMap) {
        int pos = 0;
        for (LinkedList<NurseItem.NurseItemInterface> value : treeMap.values()) {
            if (pos == position)
                return value;
            pos++;
        }
        return null;
    }
}
