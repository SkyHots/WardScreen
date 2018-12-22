package com.cheerslife.tv.pro_nursing.page;

import android.arch.lifecycle.Observer;
import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.lib_common.view.MenuTabLayout;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.R2;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem123;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.pojos.own.ChangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.DutyDoctor;
import com.cheerslife.tv.pro_nursing.pojos.own.ExchangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.Note;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.view.NurseMainDataView;
import com.cheerslife.tv.pro_nursing.view.NurseMenuCustomLinear;
import com.cheerslife.tv.pro_nursing.view.NurseUnMainRecycleView;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;
import io.realm.RealmObject;
import io.realm.RealmResults;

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
        nurseItemViewModel.getMainLiveData().observe(this, nurseItem -> {
            for (LinkedList<NurseItem.NurseItemInterface> list : nurseItem.important_data.values()) {
                for (NurseItem.NurseItemInterface item : list) {
                    P_BedSort.sortByPBed(item.getPatients());
                }
            }
            important.clear();
            important.putAll(nurseItem.important_data);
            umImportantContents.clear();
            for (NurseItem.NurseItemInterface item : nurseItem.unimportant_data) {
                P_BedSort.sortByPBed(item.getPatients());
            }
            umImportantContents.addAll(NurseItem.sortUnImportantData(nurseItem.unimportant_data));
            updateFirstData();
            updateRecycle();
        });

        nurseItemViewModel.dutyDoctor.observe(this, p_doctorDuties -> {
            if (p_doctorDuties == null)
                VLog.e("2018121212", "dutyDoctor null");
            else
                VLog.e("2018121212", "dutyDoctor " + p_doctorDuties.size());

            mDutyDoc.clear();
            mDutyDoc.addAll(p_doctorDuties);
            updateDutyDoc();
        });

        nurseItemViewModel.changeBed.observe(this, bedList -> {
            mBed.clear();
            mBed.addAll(bedList);
            updateChangeBed();
        });

        nurseItemViewModel.noteLiveData.observe(this, p_notes -> {
            mNote.clear();
            mNote.addAll(p_notes);
            updateNote();
        });

    }


    /**
     * 值班医生
     */
    private List<P_DoctorDuty> mDutyDoc = new ArrayList<>();
    private BaseAdapter docBaseAdapter;

    private void updateDutyDoc() {
        NurseMenuCustomLinear nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_doc);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (docBaseAdapter == null || listView.getAdapter() == null) {
//            nurseMenuCustomLinear.setEditView();
            docBaseAdapter = new BaseAdapter() {
                @Override
                public int getCount() {
                    if (mDutyDoc.size() > 0) {
                        VLog.e("2018121212", "mDutyDoc.size() " + mDutyDoc.size() + " " + RealmObject.isValid(mDutyDoc.get(0))
                                + " " + RealmObject.isLoaded(mDutyDoc.get(0)) + " " + RealmObject.isManaged(mDutyDoc.get(0)));
                        if (RealmObject.isValid(mDutyDoc.get(0)) == false)
                            return 0;
                    }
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
                    options.error(R.mipmap.lib_com_mandoctor_default);
                    Glide.with(getActivity()).load("").apply(options).into(img);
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
    private List<ExchangeBed> mBed = new ArrayList<>();
    private BaseAdapter bedBaseAdapter;
    private short[] opt = new short[1];

    private void updateChangeBed() {
        NurseMenuCustomLinear<ExchangeBed> nurseMenuCustomLinear = mRootView.findViewById(R.id.fragment_home_bed);
        ListView listView = nurseMenuCustomLinear.findViewById(R.id.menu_content_listview);
        if (bedBaseAdapter == null || listView.getAdapter() == null) {
            listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            bedBaseAdapter = new BaseAdapter() {

                @Override
                public int getCount() {
                    if (opt[0] == 1) {
                        return mBed.size() + 1;
                    }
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

                //
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    //暂时不用Viewholder
                    LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.nurse_home_menu_item_bed, null, false);
                    if (mBed.size() == position) {
                        layout.findViewById(R.id.item_bed_oldbed_edit).setVisibility(View.VISIBLE);
                        layout.findViewById(R.id.item_bed_newbed_edit).setVisibility(View.VISIBLE);
                    } else {
                        try {
                            ((TextView) layout.findViewById(R.id.item_bed_oldbed)).setText(mBed.get(position).oldBed.getBedNo());
                        } catch (Exception e) {
                        }
                        try {
                            ((TextView) layout.findViewById(R.id.item_bed_newbed)).setText(mBed.get(position).newBed.getBedNo());
                        } catch (Exception e) {
                        }
                    }
                    if (opt[0] == 2 || opt[0] == 3) {
                        layout.findViewById(R.id.item_bed_pigeon).setVisibility(View.VISIBLE);
                        if (opt[0] == 2) {
                            layout.setOnClickListener(view -> {
                                VLog.i("20181210");
                            });
                        }
                    }
                    return layout;
                }
            };
            nurseMenuCustomLinear.setEditView(bedBaseAdapter, mBed, opt);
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
    private List<P_Note> mNote = new ArrayList<>();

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
                    try {
                        ((TextView) layout.findViewById(R.id.item_bed_newbed)).setText(mNote.get(position).getMemoContent());
                    } catch (Exception e) {
                    }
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
            int rest = mNurseMainDataView.size() - important.size();
            if (rest > 0) {
                for (int i = 0; i < Math.abs(rest); i++) {
                    mNurseMainDataView.remove(mNurseMainDataView.size() - 1);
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
                if (pos == position) {
                    return key.getItemName();
                }

                pos++;
            }
            return "标题无";
        }
    }


    /**
     * RecycleView
     */
    @NonNull
//    private List<NurseSubItem> secNurseItems = new ArrayList<>();
    private LinkedList<NurseItem.UmImportantContent> umImportantContents = Lists.newLinkedList();
    NurseItemAdapter nurseItemAdapter;

    private void updateRecycle() {
        if (nurseItemAdapter == null || fragment_home_recyc.getAdapter() == null) {
            GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(), 6);
            gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
                @Override
                public int getSpanSize(int pos) {
                    NurseItem.UmImportantContent umImportantContent = umImportantContents.get(pos);
                    if (umImportantContent.isMultiple)
                        return umImportantContent.maxColmSpan;
                    else
                        return 1;
                }
            });
            fragment_home_recyc.setLayoutManager(gridLayoutManager);
            nurseItemAdapter = new NurseItemAdapter();
            fragment_home_recyc.setAdapter(nurseItemAdapter);
            fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
                @Override
                public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                    super.getItemOffsets(outRect, view, parent, state);
                    outRect.bottom = DisplayUtils.dip2px(NursePage.this.getActivity(), 6);
                    int index = parent.getChildAdapterPosition(view);
                    outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
                    outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
//                    if (index % 6 != 0)
//                        outRect.left = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
//                    if (index % 6 != 5)
//                        outRect.right = DisplayUtils.dip2px(NursePage.this.getActivity(), 3);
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

        @Override
        public int getItemViewType(int position) {
            NurseItem.UmImportantContent umImportantContent = umImportantContents.get(position);
            if (!umImportantContent.isMultiple) {
                return 0;
            } else {
                return 1;
            }

        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            if (i == 0) {
                View view = NursePage.this.mInflater.inflate(R.layout.nurse_menu_item, viewGroup, false);
                GridLayout frameLayout = view.findViewById(R.id.menu_item_content);
                frameLayout.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        int px = DisplayUtils.dip2px(getContext(), 4);
                        outline.setRoundRect(px, px, view.getWidth() - px, view.getHeight() - 12, 5);
                    }
                });
                return new ViewHolder(view);
            } else {
                return new ViewHolder(new NurseUnMainRecycleView(getContext()));
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
            NurseItem.UmImportantContent umImportantContent = umImportantContents.get(i);
            if (!umImportantContent.isMultiple) {
                LinearLayout layout = (LinearLayout) viewHolder.itemView;
                TextView textView = layout.findViewById(R.id.menu_title_text);
                try {
                    textView.setText(umImportantContent.unimportant_data.get(0).getName());
                    textView.setTextColor(umImportantContent.unimportant_data.get(0).getTitleColor());

                } finally {
                }
                try {
                    LinkedList<P_Patient> patients = umImportantContent.unimportant_data.get(0).p_patients;
                    CircleTextView circle = viewHolder.itemView.findViewById(R.id.maindata_item_circletv);
                    circle.setBackgroundColor(Color.parseColor("#829DA7"));
                    circle.setText(String.valueOf(patients.size()));
                    GridLayout grdview = viewHolder.itemView.findViewById(R.id.menu_item_content);
                    for (P_Patient patient : patients) {
                        if (patients.indexOf(patient) >= 12)
                            break;
                        GridLayout.LayoutParams mLayoutParams = new GridLayout.LayoutParams();
                        mLayoutParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1.0f);
//                        mLayoutParams.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1.0f);
                        mLayoutParams.height = dtp(26);
                        TextView textView1 = new TextView(getContext());
                        textView1.setLayoutParams(mLayoutParams);
//                        textView1.setBackgroundColor(Color.LTGRAY);
                        textView1.setTextColor(Color.parseColor("#636363"));
                        textView1.setTextSize(12);
                        textView1.setPadding(dtp(3), dtp(5), 0, dtp(5));
                        textView1.setText(patient.getBedNO());
                        grdview.addView(textView1);
                    }
                } catch (Exception e) {

                }
            } else {
                NurseUnMainRecycleView recycleView = (NurseUnMainRecycleView) viewHolder.itemView;
                recycleView.setDataShow(umImportantContent.unimportant_data);
            }
        }

        @Override
        public int getItemCount() {
            return umImportantContents.size();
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


    public int dtp(float dpValue) {
        return DisplayUtils.dip2px(getContext(), dpValue);
    }
}
