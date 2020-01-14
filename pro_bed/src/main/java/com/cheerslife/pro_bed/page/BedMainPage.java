package com.cheerslife.pro_bed.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.DownloadUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.ServerTimePoji;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.pro_basemodel.viewmodel.patient.PatientViewModel;
import com.cheerslife.pro_basemodel.viewmodel.pojos.PatientBedInfo;
import com.cheerslife.pro_bed.BedHelper;
import com.cheerslife.pro_bed.R;
import com.cheerslife.pro_bed.view.BedMainView;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.yzq.zxinglibrary.encode.CodeCreator;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.math.BigInteger;
import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;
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

    private PopupWindow mPopupWindow;
    private Disposable mUpdateQRCodeSubscribe;
    private boolean flag;
    PatientBedInfo patientBedInfo;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        PatientViewModel patientViewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        patientViewModel.getPatientBedInfo().removeObservers(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        info_bed_date = layout.findViewById(R.id.info_bed_date);
        info_bed_time = layout.findViewById(R.id.info_bed_time);
        //改成读取服务器的时间
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(Call<RCRespone.ServerTime> call, Response<RCRespone.ServerTime> response) {
                try {
                    ServerTimePoji data = response.body().DATA;
                    long serverTime = data.ServerTime * 1000;

                    info_bed_date.setText(TimeUtils.SDF_MMDD.format(new Date(serverTime)));
                    info_bed_time.setText(TimeUtils.SDF_HOUR_MINITES.format(new Date(serverTime)));
                } catch (Exception e) {
                    Log.e(TAG, "onResponse: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<RCRespone.ServerTime> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });

        update();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // TODO: 2020/1/8 重新创建界面 数据源置空 否则可能有问题
        clearData();
    }

    private void clearData() {
        flag = false;
        mPopupWindow = null;
        mUpdateQRCodeSubscribe = null;
        patientBedInfo = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
            mUpdateQRCodeSubscribe.dispose();
            mUpdateQRCodeSubscribe = null;
        }
    }

    public void update() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                FTPClient ftpClient = new FTPClient();
                ftpClient.connect(InetAddress.getByName(Plat.DEFAULT_HOST));
                boolean login = ftpClient.login("123", "123456");
                Log.e(TAG, "status: " + ftpClient.getStatus());
                ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
                ftpClient.enterLocalPassiveMode();
                Log.e(TAG, "login: " + login);

                FTPFile[] ftpFiles = ftpClient.listFiles();
                for (FTPFile ftpFile : ftpFiles) {
                    String name = ftpFile.getName();
                    if (name.endsWith(".apk") && name.contains("bed")) {
                        if (!flag) {
                            int ver = name.indexOf("Ver");
                            String result = name.substring(ver + 3, /*name.indexOf(".apk")*/ver + 10);
                            String versionName = AppUtils.getVersionName(getActivity());
                            Log.e("Door", "result: " + result + " versionName: " + versionName);
                            if (!result.equals(versionName)) {
                                Log.e("Tag", "update: 开始更新软件");
                                flag = true;
                                DownloadUtils downloadUtils = new DownloadUtils(getActivity());
                                String url = "http://" + Plat.DEFAULT_HOST + ":8090/app/" + name;
                                downloadUtils.downloadAPK(url, name);
                            }
                        }
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    LinearLayout layout;
    ViewGroup layout_append;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(BedMainPage.this, mRootView);
        }

        ViewPager viewPager = mRootView.findViewById(R.id.bed_main_viewpager);
        FrameLayout frameLayout = mRootView.findViewById(R.id.fl_fb);
        ImageView fab = mRootView.findViewById(R.id.imageView);
        frameLayout.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() == 0) {
                viewPager.setCurrentItem(1);
                fab.setImageResource(R.drawable.bed_ic_leave);
            } else {
                viewPager.setCurrentItem(0);
                fab.setImageResource(R.drawable.bed_ic_go);
            }
        });
        layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_layout, null, false);
        layout_append = new BedMainView(getContext());
        LinearLayout temp_layout = (LinearLayout) layout_append.getChildAt(0);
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
                            float px = getContext().getResources().getDimension(R.dimen.dimen_10_px);
                            gradientDrawable.setCornerRadii(new float[]{px, px, px, px, px, px, px, px});
                            gradientDrawable.setColor(color);
                            view1.setBackground(gradientDrawable);
                        }
                    }
                }
            }

        }

        viewPager.setOffscreenPageLimit(3);
        viewPager.setAdapter(new PagerAdapter() {

            @Override
            public float getPageWidth(int position) {
                //                return 0.99f;
                return 1f;
            }

            @Override
            public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
                super.destroyItem(container, position, object);
                if (position == 0)
                    container.removeView(layout);
                else if (position == 1) {
                    container.removeView(layout_append);
                }
            }

            @NonNull
            @Override
            public Object instantiateItem(@NonNull ViewGroup container, int position) {
                if (position == 0) {
                    container.addView(layout);
                    return layout;
                } else if (position == 1) {
                    container.addView(layout_append);
                    return layout_append;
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


        /*mFl_patient_level = layout.findViewById(R.id.fl_patient_level);
        mTv_patient_level = layout.findViewById(R.id.tv_patient_level);*/
        info_bed_no = layout.findViewById(R.id.info_bed_no);
        ivQRcode = layout.findViewById(R.id.ivQRcode);
        ivQRcode.setImageBitmap(generateCode());
        info_bed_name = layout.findViewById(R.id.info_bed_name);
        info_birthday = layout.findViewById(R.id.info_birthday);
        info_agesex = layout.findViewById(R.id.info_agesex);
        info_bed_id = layout.findViewById(R.id.info_bed_id);
        info_bed_diagnosis = layout.findViewById(R.id.info_bed_diagnosis);
        info_bed_nurse = layout.findViewById(R.id.info_bed_nurse);
        info_bed_doctor = layout.findViewById(R.id.info_bed_doctor);
        info_bed_state = layout.findViewById(R.id.info_bed_state);
        info_bed_speed = layout.findViewById(R.id.info_bed_speed);
        info_bed_date = layout.findViewById(R.id.info_bed_date);
        info_bed_time = layout.findViewById(R.id.info_bed_time);
        fragment_home_recyc = layout.findViewById(R.id.fragment_home_recyc);
        LinearLayoutManager manager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        fragment_home_recyc.setLayoutManager(manager);
        linearLayoutAdapter = new LinearLayoutAdapter();
        fragment_home_recyc.setAdapter(linearLayoutAdapter);
        fragment_home_recyc.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                super.getItemOffsets(outRect, view, parent, state);
                outRect.right = getContext().getResources().getDimensionPixelSize(R.dimen.dimen_7_px);
            }
        });
        PatientViewModel patientViewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        patientViewModel.getPatientBedInfo().observe(this, info -> {
            this.patientBedInfo = info;
            refreshView();
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_main_home;
    }

    TextView info_bed_no, info_bed_name, info_birthday, info_agesex, info_bed_id, info_bed_diagnosis,
            info_bed_nurse, info_bed_doctor, info_bed_date, info_bed_time;
    /*FrameLayout mFl_patient_level;
    TextView mTv_patient_level;*/
    ImageView ivQRcode;
    IconTextView info_bed_state, info_bed_speed;

    private Bitmap generateCode() {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA);
        String dynamicTimeString = format.format(new Date());
        //        ToastUtils.show(dynamicTimeString, Toast.LENGTH_SHORT);
        VLog.e("更新了二维码: " + dynamicTimeString);
        //设置二维码内容
        String content = Plat.BEDNO + "|" + dynamicTimeString;
        return CodeCreator.createQRCode(content, 400, 400, null);
    }

    private void refreshView() {
        // TODO: 2019/11/19
        /*String levelColor = patientBedInfo.patient.getLevelColor();
        int nurseLevel = getLevel();
        String level;
        switch (nurseLevel) {
            case 1:
                level = "Ⅰ";
                break;
            case 2:
                level = "Ⅱ";
                break;
            case 3:
                level = "Ⅲ";
                break;
            case 4:
                level = "特";
                break;
            default:
                level = "空";
        }
        mTv_patient_level.setText(level);
        if (levelColor != null) {
            mFl_patient_level.setVisibility(View.VISIBLE);

            GradientDrawable gradientDrawable = new GradientDrawable();
            float px = DisplayUtils.dip2px(getActivity(), 45);
            gradientDrawable.setCornerRadii(new float[]{0, 0, 0, 0, px, px, px, px});
            gradientDrawable.setColor(Color.parseColor(levelColor));
            mFl_patient_level.setBackground(gradientDrawable);
        } else {
            mFl_patient_level.setVisibility(View.GONE);
        }*/

        info_bed_no.setText("");
        if (patientBedInfo.patient != null) {
            String bedNo = patientBedInfo.patient.getBedNO();
            SpannableString spannableString = new SpannableString(bedNo /*+ "床"*/);
            int length = bedNo.length();
            /*if (length > 2) {
                if (bedNo.contains("加")) {
                    spannableString.setSpan(new RelativeSizeSpan(2.5f), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                } else {
                    spannableString.setSpan(new RelativeSizeSpan(3.0f), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                }
            } else if (length > 1) {
                if (bedNo.contains("加")) {
                    spannableString.setSpan(new RelativeSizeSpan(3.0f), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                } else {
                    spannableString.setSpan(new RelativeSizeSpan(3.5f), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                }
            } else {
                spannableString.setSpan(new RelativeSizeSpan(3.5f), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }*/
            spannableString.setSpan(new ForegroundColorSpan(Color.WHITE), 0, length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            info_bed_no.setText(spannableString);

            if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
                //                mUpdateQRCodeSubscribe.dispose();
            } else {
                mUpdateQRCodeSubscribe = Observable.interval(0, 300, TimeUnit.SECONDS)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(aLong -> {
                            ivQRcode.setImageBitmap(generateCode());
                        }, throwable -> {
                            ToastUtils.show(throwable.getMessage(), Toast.LENGTH_SHORT);
                        });
            }
        }
        info_bed_name.setText("");
        if (patientBedInfo.isInfoValid()) {
            info_bed_name.setText(patientBedInfo.patient.getPatientInfo().getPatientName());
        }
        info_birthday.setText("");
        if (patientBedInfo.isInfoValid()) {
            try {
                info_birthday.setText(TimeUtils.SDF_DATE.format(patientBedInfo.patient.getPatientInfo().getBirthday()));
            } catch (Exception e) {
            }
        }

        info_agesex.setText("");
        if (patientBedInfo.isInfoValid()) {
            info_agesex.setText(patientBedInfo.patient.getPatientInfo().getGender() + "  "
                    + patientBedInfo.patient.getPatientInfo().getAge());
        }
        info_bed_id.setText("");
        if (patientBedInfo.isInfoValid()) {
            info_bed_id.setText(patientBedInfo.patient.getPatientInfo().getInHosID());
        }
        info_bed_diagnosis.setText("");
        if (patientBedInfo.isInfoValid()) {
            String dia = patientBedInfo.patient.getPatientInfo().getDiagnosis();
            info_bed_diagnosis.setText(StringUtils.isBlank(dia) ? "诊断暂无" : dia);
        }
        info_bed_nurse.setText("护:");
        if (patientBedInfo.patient != null && patientBedInfo.patient.getNurse() != null) {
            SpannableString spannableString = new SpannableString("护:" + patientBedInfo.patient.getNurse().getMedicalName());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text004, null)), 0, 2,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text004)), 0, 2,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            info_bed_nurse.setText(spannableString);
        }
        info_bed_doctor.setText("医:");
        if (patientBedInfo.patient != null && patientBedInfo.patient.getDoctor() != null) {
            SpannableString spannableString = new SpannableString("医:" + patientBedInfo.patient.getDoctor().getMedicalName());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text004, null)), 0, 2,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else {
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text004)), 0, 2,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            info_bed_doctor.setText(spannableString);
        }

        if (patientBedInfo.patientStat != null) {
            info_bed_state.setVisibility(View.VISIBLE);
            info_bed_speed.setVisibility(View.VISIBLE);
            short status = patientBedInfo.patientStat.getStatus();
            switch (status) {
                case 0:
                    info_bed_state.setText(getResources().getString(R.string.libui_patient_bed));
                    break;
                case 1:
                    info_bed_state.setText(getResources().getString(R.string.libui_jiandao));
                    break;
                case 2:
                    info_bed_state.setText(getResources().getString(R.string.libui_qingjia));
                    break;
                default:
                    info_bed_state.setText(getResources().getString(R.string.libui_patient_bed));
                    break;
            }
            info_bed_state.setOnClickListener(v -> {
                if (ButtonUtils.isButtonLock(650))
                    return;
                LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_popue_state,
                        null, false);
                int width = getResources().getDimensionPixelSize(R.dimen.dimen_120_px);
                int height = DisplayUtils.dip2px(getActivity(), 165) + 2;
                //                if (mPopupWindow == null) {
                mPopupWindow = new PopupWindow(layout, width, height, false);
                mPopupWindow.setFocusable(false);
                mPopupWindow.setBackgroundDrawable(new BitmapDrawable());
                mPopupWindow.setOutsideTouchable(true);
                mPopupWindow.setTouchable(true);
                //                }
                if (!mPopupWindow.isShowing()) {
                    mPopupWindow.showAsDropDown(info_bed_state, 0, 0);
                }
                BedHelper.setStateListeren(getContext(), layout, mPopupWindow, info_bed_state);
            });
        } else {
            info_bed_state.setText(getResources().getString(R.string.libui_patient_bed));
            info_bed_state.setVisibility(View.INVISIBLE);
            info_bed_speed.setVisibility(View.INVISIBLE);
        }
        //改成读取服务器的时间
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(Call<RCRespone.ServerTime> call, Response<RCRespone.ServerTime> response) {
                try {
                    ServerTimePoji data = response.body().DATA;
                    long serverTime = data.ServerTime * 1000;

                    info_bed_date.setText(TimeUtils.SDF_MMDD.format(new Date(serverTime)));
                    info_bed_time.setText(TimeUtils.SDF_HOUR_MINITES.format(new Date(serverTime)));
                } catch (Exception e) {
                    Log.e(TAG, "onResponse: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<RCRespone.ServerTime> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });
        info_bed_time.setOnClickListener(v -> {
            if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
                clearData();
                getActivity().finish();
            }
        });

        linearLayoutAdapter.notifyDataSetChanged();
    }

    private int getLevel() {
        try {
            return patientBedInfo.patient.getPatientInfo().getNurseLevel();
        } catch (Exception e) {
            return 0;
        }
    }

    RecyclerView fragment_home_recyc;
    LinearLayoutAdapter linearLayoutAdapter;

    class LinearLayoutAdapter extends RecyclerView.Adapter {
        class ViewHolder extends RecyclerView.ViewHolder {

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
            LinearLayout layout = (LinearLayout) LayoutInflater.from(getContext()).inflate(R.layout.bed_main_right_item,
                    viewGroup, false);
            return new ViewHolder(layout);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int nj) {
            P_PatientMatter matter = patientBedInfo.patientEventList.get(nj);
            GradientDrawable gradientDrawable = new GradientDrawable();
            float px = getContext().getResources().getDimension(R.dimen.dimen_25_px);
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
            } else if (ten >= 4 && ten < 8) {
                gent1++;
                gent2 = (ten - 4) * 16 + unit + 128;
            } else if (ten >= 8 && ten < 12) {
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
            if (null == patientBedInfo) {
                return 0;
            } else {
                if (patientBedInfo.patientEventList == null)
                    return 0;
                else
                    return patientBedInfo.patientEventList.size();
            }
        }
    }

}
