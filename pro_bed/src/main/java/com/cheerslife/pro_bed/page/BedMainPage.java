package com.cheerslife.pro_bed.page;

import android.annotation.SuppressLint;
import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_PatientInfo;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.pro_basemodel.viewmodel.patient.PatientViewModel;
import com.cheerslife.pro_basemodel.viewmodel.pojos.PatientBedInfo;
import com.cheerslife.pro_bed.R;
import com.cheerslife.pro_bed.view.BedMainView;
import com.cheerslife.pro_bed.view.LoopLinearLayoutManager;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yzq.zxinglibrary.encode.CodeCreator;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import butterknife.ButterKnife;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Author:rent
 * date:2019/7/10
 * des:
 */
public class BedMainPage extends BaseFragment {

    private Disposable mUpdateQRCodeSubscribe;
    private PatientBedInfo mPatientBedInfo;
    private ViewPager mViewPager;
    private ImageView mFab;
    private LinearLayout mMainView;
    private ViewGroup mAppendViewGroup;
    private LinearLayoutAdapter mLinearLayoutAdapter;
    private TextView mInfoBedNo, mInfoBedName, mInfoBirthday, mInfoSex, mInfoBedId,
            mInfoBedNurse, mInfoBedDoctor, mInfoBedTime, mInfoNurseLevel, mInfoEat, mInfoAllergy, mInfoSegregation;
    private ImageView mQRcode;
    private LoopLinearLayoutManager mLinearLayoutManager;
    private RecyclerView mRecyclerViewRight;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean isResume = true;
    private boolean mStopEventScroll;
    private final Handler mStopEventScrollHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel patientViewModel = ViewModelProviders.of(Objects.requireNonNull(getActivity())).get(PatientViewModel.class);
        patientViewModel.getPatientBedInfo().removeObservers(this);
    }

    @Subscribe
    public void onReturn(Event.ReturnEvent event) {
        if (!UIService.getInstance().isHome()) {
            UIService.getInstance().returnHome();
        }
        if (mViewPager != null) {
            mViewPager.setCurrentItem(0);
            mFab.setImageResource(R.drawable.bed_ic_go);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        Log.e("bb", "onEvent: ");
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        clearData();
    }

    private void clearData() {
        if (mLinearLayoutManager != null)
            mLinearLayoutManager.setLoopEnabled(false);
        mHandler.removeCallbacksAndMessages(null);
        mUpdateQRCodeSubscribe = null;
        mPatientBedInfo = null;
    }

    private void resetData() {
        mInfoBedName.setText("");
        mInfoNurseLevel.setText("");
        mInfoSex.setText("");
        mInfoBedId.setText("");
        mInfoBedNurse.setText("");
        mInfoBedDoctor.setText("");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
            mUpdateQRCodeSubscribe.dispose();
            mUpdateQRCodeSubscribe = null;
        }
    }

    @SuppressLint("InflateParams")
    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(BedMainPage.this, mRootView);
        }

        mViewPager = mRootView.findViewById(R.id.bed_main_viewpager);
        FrameLayout frameLayout = mRootView.findViewById(R.id.fl_fb);
        mFab = mRootView.findViewById(R.id.imageView);
        frameLayout.setOnClickListener(v -> {
            if (mViewPager.getCurrentItem() == 0) {
                mViewPager.setCurrentItem(1);
                mFab.setImageResource(R.drawable.bed_ic_leave);
            } else {
                mViewPager.setCurrentItem(0);
                mFab.setImageResource(R.drawable.bed_ic_go);
            }
        });
        mMainView = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_layout, null, false);
        mAppendViewGroup = new BedMainView(getContext());
        LinearLayout temp_layout = (LinearLayout) mAppendViewGroup.getChildAt(0);
        for (int index = 0; index < temp_layout.getChildCount(); index++) {
            View view = temp_layout.getChildAt(index);
            if (view instanceof LinearLayout) {
                LinearLayout group = (LinearLayout) view;
                for (int ndx = 0; ndx < group.getChildCount(); ndx++) {
                    View view1 = group.getChildAt(ndx);
                    if (view1 instanceof FrameLayout) {
                        Drawable background = view1.getBackground();
                        if (background instanceof ColorDrawable) {
                            ColorDrawable colordDrawable = (ColorDrawable) background;
                            int color = colordDrawable.getColor();
                            GradientDrawable gradientDrawable = new GradientDrawable();
                            float px = Objects.requireNonNull(getContext()).getResources().getDimension(R.dimen.dimen_10_px);
                            gradientDrawable.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
                            gradientDrawable.setColor(color);
                            view1.setBackground(gradientDrawable);
                        }
                    }
                }
            }
        }

        mViewPager.setOffscreenPageLimit(3);
        mViewPager.setAdapter(new PagerAdapter() {

            @Override
            public float getPageWidth(int position) {
                return 1f;
            }

            @Override
            public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
                super.destroyItem(container, position, object);
                if (position == 0)
                    container.removeView(mMainView);
                else if (position == 1) {
                    container.removeView(mAppendViewGroup);
                }
            }

            @NonNull
            @Override
            public Object instantiateItem(@NonNull ViewGroup container, int position) {
                if (position == 0) {
                    container.addView(mMainView);
                    return mMainView;
                } else if (position == 1) {
                    container.addView(mAppendViewGroup);
                    return mAppendViewGroup;
                }
                return new View(getContext());
            }

            @Override
            public int getCount() {
                return 2;
            }

            @Override
            public boolean isViewFromObject(@NonNull View view, @NonNull Object o) {
                return view == o;
            }
        });

        mInfoBedNo = mMainView.findViewById(R.id.info_bed_no);
        mInfoNurseLevel = mMainView.findViewById(R.id.info_nurse_level);
        mInfoEat = mMainView.findViewById(R.id.info_eat);
        mInfoAllergy = mMainView.findViewById(R.id.info_allergy);
        mInfoSegregation = mMainView.findViewById(R.id.info_segregation);
        mQRcode = mMainView.findViewById(R.id.ivQRcode);
        mInfoBedName = mMainView.findViewById(R.id.info_bed_name);
        mInfoBirthday = mMainView.findViewById(R.id.info_birthday);
        mInfoSex = mMainView.findViewById(R.id.info_sex);
        mInfoBedTime = mMainView.findViewById(R.id.info_bed_time);
        mInfoBedId = mMainView.findViewById(R.id.info_bed_id);
        mInfoBedNurse = mMainView.findViewById(R.id.info_bed_nurse);
        mInfoBedDoctor = mMainView.findViewById(R.id.info_bed_doctor);
        mRecyclerViewRight = mMainView.findViewById(R.id.fragment_home_recyc);
        mLinearLayoutManager = new LoopLinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        mRecyclerViewRight.setLayoutManager(mLinearLayoutManager);
        mLinearLayoutAdapter = new LinearLayoutAdapter();
        mRecyclerViewRight.setAdapter(mLinearLayoutAdapter);
        mRecyclerViewRight.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                outRect.right = Objects.requireNonNull(getContext()).getResources().getDimensionPixelSize(R.dimen.dimen_7_px);
            }
        });
        mRecyclerViewRight.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                mStopEventScroll = true;
                mStopEventScrollHandler.removeCallbacksAndMessages(null);
                mStopEventScrollHandler.postDelayed(() -> mStopEventScroll = false, 5000);
                return super.onInterceptTouchEvent(rv, e);
            }
        });
        PatientViewModel patientViewModel = ViewModelProviders.of(Objects.requireNonNull(getActivity())).get(PatientViewModel.class);
        patientViewModel.getPatientBedInfo().observe(this, info -> {
            this.mPatientBedInfo = info;
            refreshView();
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_main_home;
    }

    private Bitmap generateCode() {
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        String content = null;
        if (mPatientBedInfo.isInfoValid()) {
            content = gson.toJson(mPatientBedInfo.patient.getPatientInfo());
        }
        return CodeCreator.createQRCode(content, 400, 400, null);
    }

    @Override
    public void onResume() {
        super.onResume();
        isResume = true;
        Plat.IsResume = true;
        HttpRestCloudService.ModelHttp.refresh();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onPause() {
        super.onPause();
        isResume = false;
        Plat.IsResume = false;
    }

    private void refreshView() {
        updateEventList();

        mInfoBedNo.setText("");
        if (mPatientBedInfo.patient != null) {
            String bedNo = mPatientBedInfo.patient.getBedNO();
            mInfoBedNo.setTextColor(Color.WHITE);
            mInfoBedNo.setText(bedNo);
            if (mUpdateQRCodeSubscribe == null) {
                mUpdateQRCodeSubscribe = Observable
                        .interval(0, 300, TimeUnit.SECONDS)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(aLong -> {
                            if (isResume) {
                                mQRcode.setImageBitmap(generateCode());
                            }
                        });
            }
        }
        resetData();
        if (mPatientBedInfo.isInfoValid()) {
            mInfoBedName.setText(mPatientBedInfo.patient.getPatientInfo().getPatientName());
            mInfoNurseLevel.setText(mPatientBedInfo.patient.getPatientInfo().getNurseLevelString());
            mInfoSex.setText(mPatientBedInfo.patient.getPatientInfo().getGender());
            mInfoBirthday.setText(mPatientBedInfo.patient.getPatientInfo().getAge());
            mInfoBedId.setText(mPatientBedInfo.patient.getPatientInfo().getInHosID());
            int inHosDate = mPatientBedInfo.patient.getPatientInfo().getInHosDate();
            long serverTime = inHosDate * 1000L;
            mInfoBedTime.setText(TimeUtils.SDF_DATE_0.format(new Date(serverTime)));
            if (mPatientBedInfo.patient.getNurse() != null) {
                mInfoBedNurse.setText(mPatientBedInfo.patient.getNurse().getMedicalName());
            }
            if (mPatientBedInfo.patient.getDoctor() != null) {
                mInfoBedDoctor.setText(mPatientBedInfo.patient.getDoctor().getMedicalName());
            }
        }
        mInfoBedTime.setOnClickListener(v -> {
            mStopEventScroll = true;
            mStopEventScrollHandler.removeCallbacksAndMessages(null);
            mStopEventScrollHandler.postDelayed(() -> mStopEventScroll = false, 5000);
            if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
                clearData();
                Objects.requireNonNull(getActivity()).finish();
            }
        });
    }

    private boolean isAtRecyclerViewEnd() {
        LinearLayoutManager layoutManager = (LinearLayoutManager) mRecyclerViewRight.getLayoutManager();
        int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
        int itemCount = mRecyclerViewRight.getAdapter().getItemCount();
        return lastVisibleItemPosition == itemCount - 1;
    }

    private void startAutoScroll() {
        //大于6条数据开启轮询滚动
        if (mPatientBedInfo.patientEventList.size() > 6) {
            int duration = 5000;
            mHandler.removeCallbacksAndMessages(null);
            int speed = DisplayUtils.dip2px(getContext(), (98 + 6) * 6);
            int totalWidth = DisplayUtils.dip2px(getContext(), 98 * (mPatientBedInfo.patientEventList.size() - 1));
            Interpolator interpolator = new AccelerateDecelerateInterpolator();
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    if (!mStopEventScroll) {
                        if (isAtRecyclerViewEnd()) {
                            mRecyclerViewRight.smoothScrollBy(-totalWidth, 0, interpolator);
                        } else {
                            mRecyclerViewRight.smoothScrollBy(speed, 0, interpolator);
                        }
                    }
                    mHandler.postDelayed(this, duration);
                }
            };
            mHandler.postDelayed(runnable, duration);
        }
    }

    private void updateEventList() {
        if (mPatientBedInfo.isInfoValid()) {
            P_PatientInfo patientInfo = mPatientBedInfo.patient.getPatientInfo();
            HttpRestCloudService.getInstance().GetPatientMatters(Plat.OFFICEID, patientInfo.getInHosID(),
                    patientInfo.getInHosTimes()).enqueue(new Callback<RCRespone.BedMatterListInfoRes>() {
                @Override
                public void onResponse(@NonNull Call<RCRespone.BedMatterListInfoRes> call,
                                       @NonNull Response<RCRespone.BedMatterListInfoRes> response) {
                    if (response.body() != null) {
                        // 从护理项目中筛选并过滤出饮食，过敏，隔离信息
                        ArrayList<P_PatientMatter> matters = new ArrayList<>(response.body().DATA);
                        List<P_PatientMatter> patientEventList = response.body() != null ? matters : new ArrayList<>();
                        List<String> eatList = P_PatientMatter.findObjects(patientEventList, P_PatientMatter.EAT_NAMES_TO_FIND);
                        List<String> allergyList = P_PatientMatter.findObjects(patientEventList, P_PatientMatter.ALLERGY_NAMES_TO_FIND);
                        List<String> segregationList = P_PatientMatter.findLikeSegregation(patientEventList);
                        String eatNames = eatList.toString().substring(1, eatList.toString().length() - 1);
                        mInfoEat.setText(TextUtils.isEmpty(eatNames) ? "" : eatNames);
                        String allergyNames = allergyList.toString().substring(1, allergyList.toString().length() - 1);
                        mInfoAllergy.setText(TextUtils.isEmpty(allergyNames) ? "" : allergyNames);
                        String segregationNames = segregationList.toString().substring(1, segregationList.toString().length() - 1);
                        mInfoSegregation.setText(TextUtils.isEmpty(segregationNames) ? "" : segregationNames);

                        mPatientBedInfo.patientEventList = P_PatientMatter.filterObjects(patientEventList);
                        mLinearLayoutAdapter.notifyDataSetChanged();
                        mLinearLayoutManager.setLoopEnabled(true);
                        startAutoScroll();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<RCRespone.BedMatterListInfoRes> call, @NonNull Throwable t) {
                    mPatientBedInfo.patientEventList = new ArrayList<>();
                    mLinearLayoutAdapter.notifyDataSetChanged();
                }
            });
        } else {
            mPatientBedInfo.patientEventList = new ArrayList<>();
            mLinearLayoutAdapter.notifyDataSetChanged();
        }
    }

    class LinearLayoutAdapter extends RecyclerView.Adapter<LinearLayoutAdapter.ViewHolder> {
        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public LinearLayoutAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_right_item,
                    viewGroup, false);
            return new ViewHolder(layout);
        }

        @Override
        public void onBindViewHolder(@NonNull LinearLayoutAdapter.ViewHolder viewHolder, int nj) {
            P_PatientMatter matter = mPatientBedInfo.patientEventList.get(nj);
            GradientDrawable gradientDrawable = new GradientDrawable();
            float px = Objects.requireNonNull(getContext()).getResources().getDimension(R.dimen.dimen_25_px);
            gradientDrawable.setCornerRadii(new float[]{px, px, 0, 0, px, px, 0, 0});
            String color = matter.getBackgroundColor();
            if (!StringUtils.isNullOrEmpty(color))
                gradientDrawable.setColor(Color.parseColor(matter.getBackgroundColor()));
            else
                gradientDrawable.setColor(getContext().getResources().getColor(R.color.libui_109));

            LinearLayout layout = (LinearLayout) viewHolder.itemView;
            layout.setBackground(gradientDrawable);
            IconTextView iconTextView = layout.findViewById(R.id.main_item_icon);

            String string = matter.getIconPath();
            char[] strings = string.toCharArray();
            String[] strings1 = new String[2];
            strings1[0] = String.valueOf(strings[0]);
            strings1[1] = String.valueOf(strings[1]);
            int ten = Integer.parseInt(new BigInteger(strings1[0], 16).toString());
            int unit = Integer.parseInt(new BigInteger(strings1[1], 16).toString());
            int gent = 238;
            int gent1 = 164;
            int gent2 = 128;
            if (ten <= 3) {
                gent2 = ten * 16 + unit + 128;
            } else if (ten < 8) {
                gent1++;
                gent2 = (ten - 4) * 16 + unit + 128;
            } else if (ten < 12) {
                gent1 = gent1 + 2;
                gent2 = (ten - 8) * 16 + unit + 128;
            }
            byte[] bytes = new byte[3];
            bytes[0] = (byte) gent;
            bytes[1] = (byte) gent1;
            bytes[2] = (byte) gent2;
            iconTextView.setText(new String(bytes));
            iconTextView.setTextColor(Color.parseColor(matter.getBackgroundColor()));
            TextView iconTextView1 = layout.findViewById(R.id.main_item_text);
            String text = matter.getMatterName();
            if ("".equals(text) || text == null || text.length() == 0) {
                return;
            }
            int m = text.length();
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < m; i++) {
                CharSequence index = text.subSequence(i, i + 1);
                sb.append(index).append("\n");
            }
            iconTextView1.setText(sb);
        }

        @Override
        public int getItemCount() {
            if (null == mPatientBedInfo || mPatientBedInfo.patientEventList == null) {
                return 0;
            } else {
                return mPatientBedInfo.patientEventList.size();
            }
        }
    }

}
