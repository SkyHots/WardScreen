package com.cheerslife.pro_door.page;


import android.arch.lifecycle.ViewModelProviders;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.DownloadUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.ServerTimePoji;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.pro_basemodel.viewmodel.patient.PatientViewModel;
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.pro_door.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AppUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.yzq.zxinglibrary.encode.CodeCreator;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.net.InetAddress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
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

import static com.cheerslife.utils.api.TimeUtils.SDF_HOUR_MINITES;

/**
 * Author:rent
 * date:2019/3/18
 * des:
 */
public class DoorMainPage extends BaseFragment {

    private static final String TAG = "DoorMainPage";

    private Disposable mUpdateQRCodeSubscribe;
    private ImageView mZingCode;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
            mUpdateQRCodeSubscribe.dispose();
            mUpdateQRCodeSubscribe = null;
        }
        VLog.e("DoorMainPage", "onDestroyView: ");
        PatientViewModel patientViewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        patientViewModel.getPatients().removeObservers(this);
    }

    @Subscribe
    public void onReturn(Event.ReturnEvent event) {
        if (!UIService.getInstance().isHome()) {
            UIService.getInstance().returnHome();
        }
    }

    // : 2019/8/9 请求查看是否有更新
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        main_time = mRootView.findViewById(R.id.main_time);
        //改成读取服务器的时间
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(Call<RCRespone.ServerTime> call, Response<RCRespone.ServerTime> response) {
                try {
                    ServerTimePoji data = response.body().DATA;
                    long serverTime = data.ServerTime * 1000;
                    main_time.setText(SDF_HOUR_MINITES.format(new Date(serverTime)));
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
        clearData();
    }

    private void clearData() {
        flag = false;
        mUpdateQRCodeSubscribe = null;
    }

    private boolean flag;

    // : 2019/10/10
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
                    if (name.endsWith(".apk") && name.contains("door")) {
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

    TextView door_main_office_num;
    TextView main_wardname, main_time;
    LinearLayout main_layout_content;
    LinearLayout main_layout_bom;
    FrameLayout main_layout_noti;

    @Override
    protected void initWidget() {
        VLog.e(TAG, "initWidget" + mUpdateQRCodeSubscribe);
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(DoorMainPage.this, mRootView);
        }
        mZingCode = mRootView.findViewById(R.id.iv_zing_code);
        mZingCode.setImageBitmap(generateCode());
        door_main_office_num = mRootView.findViewById(R.id.door_main_office_num);
        main_wardname = mRootView.findViewById(R.id.main_wardname);
        main_time = mRootView.findViewById(R.id.main_time);
        //改成读取服务器的时间
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(Call<RCRespone.ServerTime> call, Response<RCRespone.ServerTime> response) {
                try {
                    ServerTimePoji data = response.body().DATA;
                    long serverTime = data.ServerTime * 1000;
                    main_time.setText(SDF_HOUR_MINITES.format(new Date(serverTime)));
                } catch (Exception e) {
                    Log.e(TAG, "onResponse: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(Call<RCRespone.ServerTime> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });
        main_time.setOnClickListener(v -> {
            if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
                clearData();
                getActivity().finish();
            }
        });
        main_layout_bom = mRootView.findViewById(R.id.main_layout_bom);
        main_layout_noti = mRootView.findViewById(R.id.main_layout_noti);
        main_wardname.setText(Plat.OFFICENAME);
        String wardName = Plat.WARDNAME + " ";
        SpannableString spannableString = new SpannableString(wardName);
        spannableString.setSpan(new RelativeSizeSpan(4f), 0, wardName.indexOf(" "), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        door_main_office_num.setText(spannableString);
        main_layout_content = mRootView.findViewById(R.id.main_layout_content);
        PatientViewModel patientViewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        patientViewModel.getPatients().observe(this, p_doorBeds -> {
            main_layout_content.removeAllViews();
            if (p_doorBeds == null || p_doorBeds.size() <= 0)
                return;
            updateView(p_doorBeds);
        });
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_main_layout;
    }

    private void updateView(List<P_DoorBed> beds) {
        List<P_DoorBed> mBeds = Plat.getRealm().copyFromRealm(beds);
        updateContentView(mBeds);
        updateBotomView();
    }

    private void updateContentView(List<P_DoorBed> beds) {
        if (beds.size() > 3) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) main_layout_bom.getLayoutParams();
            params.weight = (float) 0.18;
            main_layout_bom.setLayoutParams(params);
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) main_layout_noti.getLayoutParams();
            params1.height = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_140_px));
            main_layout_noti.setLayoutParams(params1);
            addItemView2(beds, R.layout.door_item_threeormore);
        } else if (beds.size() == 3) {
            addItemView2(beds, R.layout.door_item_threeormore);
        } else if (beds.size() == 2) {
            addItemView2(beds, R.layout.door_item_two);
        } else if (beds.size() == 1) {
            addItemView2(beds, R.layout.door_item_one);
        }
    }

    // : 2019/10/25 获取工作照
    private void addItemView2(List<P_DoorBed> beds, int view) {
        for (P_DoorBed bed : beds) {
            LayoutInflater.from(getContext()).inflate(view, main_layout_content);
            LinearLayout layout = (LinearLayout) main_layout_content.getChildAt(main_layout_content.getChildCount() - 1);
            TextView textView = layout.findViewById(R.id.item_bedno);
            String bedContent = bed.getBedNO();
            SpannableString string = new SpannableString(bedContent);
            if (bedContent.contains("加")) {
                if (bedContent.length() > 2) {
                    string.setSpan(new RelativeSizeSpan(4.5f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                } else {
                    string.setSpan(new RelativeSizeSpan(5.0f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
                }
            } else {
                string.setSpan(new RelativeSizeSpan(5.5f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            if (bed.getLevelColor() != null)
                string.setSpan(new ForegroundColorSpan(Color.parseColor(bed.getLevelColor())),
                        0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            else {
                string.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text005)),
                        0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            textView.setText(string);
            TextView item_name = layout.findViewById(R.id.item_name);
            if (bed.getPatientInfo() != null)
                item_name.setText(P_FindOfficeConfig.FindNameConfigString(P_FindOfficeConfig.OFFICECONFIG.NAMEDISPLAYED,
                        bed.getPatientInfo().getPatientName()));

            if (beds.size() == 3) {
                LinearLayout.LayoutParams params2 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.door_main_three_nurse).getLayoutParams();
                params2.rightMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_0_px));
                layout.findViewById(R.id.door_main_three_nurse).setLayoutParams(params2);
                LinearLayout.LayoutParams params3 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.door_main_three_doctor).getLayoutParams();
                params3.leftMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_0_px));
                layout.findViewById(R.id.door_main_three_doctor).setLayoutParams(params3);

                LinearLayout.LayoutParams params =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_nurse_img).getLayoutParams();
                params.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_5_px));
                layout.findViewById(R.id.item_nurse_img).setLayoutParams(params);
                LinearLayout.LayoutParams params1 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_nurse_txt).getLayoutParams();
                params1.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_20_px));
                layout.findViewById(R.id.item_nurse_txt).setLayoutParams(params1);

                LinearLayout.LayoutParams params4 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_doctor_img).getLayoutParams();
                params4.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_5_px));
                layout.findViewById(R.id.item_doctor_img).setLayoutParams(params4);
                LinearLayout.LayoutParams params5 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_doctor_txt).getLayoutParams();
                params5.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_20_px));
                layout.findViewById(R.id.item_doctor_txt).setLayoutParams(params5);
            }
            String baseUrl = "http://" + Plat.DEFAULT_HOST + ":" + 900 + "/api/resourceCenter";
            if (bed.getNurse() != null) {
                String url = baseUrl + bed.getNurse().getWorkPhotoUrl();
                Log.e(TAG, "nurseWorkPhotoUrl: " + url);
                ImageView nurseIcon = (ImageView) layout.findViewById(R.id.item_nurse_img);
                Glide.with(this).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nurseIcon);
                ((TextView) layout.findViewById(R.id.item_nurse_name)).setText(bed.getNurse().getMedicalName());
                nurseIcon.setOnClickListener(v -> {
                    loadWebView(3, bed);
                });
            }

            if (bed.getDoctor() != null) {
                String url = baseUrl + bed.getDoctor().getWorkPhotoUrl();
                Log.e(TAG, "doctorWorkPhotoUrl: " + url);
                ImageView doctorIcon = (ImageView) layout.findViewById(R.id.item_doctor_img);
                Glide.with(this).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_man_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_man_default))
                        .into(doctorIcon);
                doctorIcon.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadWebView(2, bed);
                    }
                });
                ((TextView) layout.findViewById(R.id.item_doc_name)).setText(bed.getDoctor().getMedicalName());
            }
        }
    }

    private void updateBotomView() {
        //医院介绍
        mRootView.findViewById(R.id.main_layout_hospital).setOnClickListener(view -> loadWebView(0, null));
        //科室介绍
        mRootView.findViewById(R.id.main_layout_office).setOnClickListener(view -> loadWebView(1, null));
        //导航
        mRootView.findViewById(R.id.main_layout_nav).setOnClickListener(view -> {
            //            loadWebView(4);
            Call<RCRespone.GetOfficeNavigationRes> call = HttpRestCloudService.GetOfficeNavigation(Plat.OFFICEID);
            call.enqueue(new Callback<RCRespone.GetOfficeNavigationRes>() {
                @Override
                public void onResponse(Call<RCRespone.GetOfficeNavigationRes> call,
                                       Response<RCRespone.GetOfficeNavigationRes> response) {
                    RCRespone.GetOfficeNavigationRes body = response.body();
                    // TODO: 2019/11/19 加载导航的图片
                    if (body != null) {
                        String baseUrl = "http://" + Plat.DEFAULT_HOST + ":" + 900 + "/api/resourceCenter";
                        String path = body.DATA;
                        String url = baseUrl + path;
                        Bundle bundle = new Bundle();
                        bundle.putString("URL", url);
                        VLog.e("webUrl", url);
                        UIService.getInstance().postPage(DoorPageKey.FullScreen, bundle);
                    } else {
                        onFailure(null, new Throwable(response.message()));
                    }
                }

                @Override
                public void onFailure(Call<RCRespone.GetOfficeNavigationRes> call, Throwable t) {
                    ToastUtils.show(t.getMessage(), Toast.LENGTH_SHORT);
                }
            });
        });
        //        mRootView.findViewById(R.id.main_layout_notice).setOnClickListener(view -> loadWebView(4));

        if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
            //            mUpdateQRCodeSubscribe.dispose();
        } else {
            mUpdateQRCodeSubscribe = Observable.interval(0, 300, TimeUnit.SECONDS)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(aLong -> {
                        mZingCode.setImageBitmap(generateCode());
                    }, throwable -> {
                        ToastUtils.show(throwable.getMessage(), Toast.LENGTH_SHORT);
                    });
        }
    }

    private Bitmap generateCode() {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA);
        String dynamicTimeString = format.format(new Date());
        //        ToastUtils.show(dynamicTimeString, Toast.LENGTH_SHORT);
        VLog.e("更新了二维码: " + dynamicTimeString);
        //设置二维码内容
        String content = Plat.WARDID + "|" + dynamicTimeString;
        return CodeCreator.createQRCode(content, 400, 400, null);
    }

    private long sTime = 0;

    private void loadWebView(int DisplayType, P_DoorBed doorBed) {
        long eTime = System.currentTimeMillis();
        if (eTime - sTime < 1000) {
            return;
        } else {
            sTime = eTime;
        }
        P_DoorIntro doorIntro = Plat.getRealm().where(P_DoorIntro.class).equalTo("DisplayType", DisplayType).findFirst();
        if (doorIntro != null) {
            if (DisplayType == 1) {//科室简介
                String url = doorIntro.getUrl();
                if (StringUtils.isNotBlank(url)) {
                    StringBuilder str = new StringBuilder(url);
                    str.append("?officeID=");
                    str.append(Plat.OFFICEID);
                    String webUrl = str.toString();
                    VLog.e(TAG, "科室介绍url: " + webUrl);

                    Bundle bundle = new Bundle();
                    bundle.putString("URL", webUrl);
                    UIService.getInstance().postPage(DoorPageKey.DoorIntro, bundle);
                } else {
                    ToastUtils.show("获取的科室介绍url为空", Toast.LENGTH_SHORT);
                }
            } else if (DisplayType == 2) {//医生
                String url = doorIntro.getUrl();
                if (StringUtils.isNotBlank(url)) {
                    StringBuilder str = new StringBuilder(url);
                    str.append("?officeID=");
                    str.append(Plat.OFFICEID).append("&")
                            .append("type=").append("0")
                            .append("&").append("id=")
                            .append(doorBed.getDoctor().getMedicalInfoID());
                    String webUrl = str.toString();
                    VLog.e(TAG, "主治医生url: " + webUrl);

                    Bundle bundle = new Bundle();
                    bundle.putString("URL", webUrl);
                    UIService.getInstance().postPage(DoorPageKey.DoorIntro, bundle);
                } else {
                    ToastUtils.show("获取的主治医生url为空", Toast.LENGTH_SHORT);
                }
            } else if (DisplayType == 3) {//护士
                String url = doorIntro.getUrl();
                if (StringUtils.isNotBlank(url)) {
                    StringBuilder str = new StringBuilder(url);
                    str.append("?officeID=");
                    str.append(Plat.OFFICEID).append("&")
                            .append("type=").append("1")
                            .append("&").append("id=")
                            .append(doorBed.getNurse().getMedicalInfoID());
                    String webUrl = str.toString();
                    VLog.e(TAG, "管床护士url: " + webUrl);

                    Bundle bundle = new Bundle();
                    bundle.putString("URL", webUrl);
                    UIService.getInstance().postPage(DoorPageKey.DoorIntro, bundle);
                } else {
                    ToastUtils.show("获取的管床护士url为空", Toast.LENGTH_SHORT);
                }
            } else {
                Bundle bundle = new Bundle();
                bundle.putString("URL", doorIntro.getUrl());
                VLog.e("webUrl", doorIntro.getUrl());
                UIService.getInstance().postPage(DoorPageKey.DoorIntro, bundle);
                /*http://172.16.0.130:900/api/resourceCenter/portrait/Pic_1713598b-406c-4d55-b9d1-f2a36396a601.png*/
            }

        }
    }
}
