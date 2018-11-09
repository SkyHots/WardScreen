package com.cheerslife.tv.pro_nursing.page;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProvider;
import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.graphics.Rect;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.view.MenuTabLayout;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.view.NurseMainDataView;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

/**
 * Author:rent
 * date:2018/10/31
 * des:
 */
public class NursePage extends HeadPage {

    @BindView(R.id.fragment_home_recyc)
    RecyclerView fragment_home_recyc;

    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }


    @Override
    protected int getLayoutId() {
        return R.layout.nurse_fragment_home_;
    }

    @Override
    protected void initWidget() {
        super.initWidget();
        initDefaultwidget();
        updateRecycle();
        updateFirstData();

        initViewModel();
    }

    NurseItemViewModel nurseItemViewModel;

    private void initViewModel() {
        nurseItemViewModel = ViewModelProviders.of(this).get(NurseItemViewModel.class);
        nurseItemViewModel.getMainData().observe(this, nurseItems -> {
            mNurseItems = nurseItems;
            updateFirstData();
        });
        nurseItemViewModel.getUnMainData().observe(this, nurseItems -> {
            secNurseItems = nurseItems;
            updateRecycle();
        });
    }

    /**
     * 初始化值班医生 换床 便签
     */
    private void initDocBedNote() {

    }


    /**
     * 初始化第一项数据区域（重要数据区域）
     */


    /**
     * viewpager
     */
    @NonNull
    private List<NurseItem> mNurseItems = new ArrayList<>();
    PagerAdapter mPagerAdapter;
    List<NurseMainDataView> mNurseMainDataView = new ArrayList<>();

    private void updateFirstData() {
        if (mPagerAdapter == null) {
            MenuTabLayout menuTabLayout = mRootView.findViewById(R.id.fragment_home_menutab);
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
            mNurseMainDataView.get(position).setDataShow(mNurseItems.get(position).getPeriodItems());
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
            return mNurseItems.get(position).getName();
        }
    }


    /**
     * RecycleView
     */


    @NonNull
    private List<NurseSubItem> secNurseItems = new ArrayList<>();
    NurseItemAdapter nurseItemAdapter;

    private void updateRecycle() {
        if (nurseItemAdapter == null) {
            fragment_home_recyc = mRootView.findViewById(R.id.fragment_home_recyc);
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
}
