package com.cheerslife.pro_door.page;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.ServerTimePoji;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.pro_door.R;
import com.cheerslife.pro_door.view.GestureImpl;
import com.cheerslife.pro_door.view.MyLinearLayout;
import com.cheerslife.pro_door.view.MyScrollView;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.yzq.zxinglibrary.encode.CodeCreator;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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
    private long mServerTime = System.currentTimeMillis();

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mUpdateQRCodeSubscribe != null && !mUpdateQRCodeSubscribe.isDisposed()) {
            mUpdateQRCodeSubscribe.dispose();
            mUpdateQRCodeSubscribe = null;
        }
    }

    @Subscribe
    public void onReturn(Event.ReturnEvent event) {
        if (!UIService.getInstance().isHome()) {
            UIService.getInstance().returnHome();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        mMainTime = mRootView.findViewById(R.id.main_time);
        updateTime();
    }

    private void updateTime() {
        HttpRestCloudService.getInstance().GetServerTime().enqueue(new Callback<RCRespone.ServerTime>() {
            @Override
            public void onResponse(@NonNull Call<RCRespone.ServerTime> call, @NonNull Response<RCRespone.ServerTime> response) {
                try {
                    ServerTimePoji data = response.body().DATA;
                    mServerTime = data.ServerTime * 1000;
                    mMainTime.setText(SDF_HOUR_MINITES.format(new Date(mServerTime)));
                } catch (Exception e) {
                    mMainTime.setText(SDF_HOUR_MINITES.format(new Date()));
                }
            }

            @Override
            public void onFailure(Call<RCRespone.ServerTime> call, Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });
    }

    private TextView mMainTime;
    private LinearLayout mMainLayoutContent;
    private MyScrollView mNestedScrollView;
    private LinearLayout mMainLayoutContentFive;
    private LinearLayout mMainLayoutBom;
    private FrameLayout mMainLayoutNoti;
    private GestureDetector mDetector;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void initWidget() {
        mDetector = new GestureDetector(mActivity, new GestureImpl());
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(DoorMainPage.this, mRootView);
        }

        MyLinearLayout rootView = mRootView.findViewById(R.id.ll_door);
        rootView.setOnTouchListener((v, event) -> mDetector.onTouchEvent(event));

        mZingCode = mRootView.findViewById(R.id.iv_zing_code);
        mZingCode.setImageBitmap(generateCode());
        TextView officeNo = mRootView.findViewById(R.id.door_main_office_num);
        TextView main_wardname = mRootView.findViewById(R.id.main_wardname);
        mMainTime = mRootView.findViewById(R.id.main_time);
        updateTime();
        mMainTime.setOnClickListener(v -> {
            if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
                mActivity.finish();
            }
        });
        mMainLayoutBom = mRootView.findViewById(R.id.main_layout_bom);
        mMainLayoutNoti = mRootView.findViewById(R.id.main_layout_noti);
        main_wardname.setText(Plat.OFFICENAME);
        String wardName = Plat.WARDNAME == null ? "" : Plat.WARDNAME;
        SpannableString spannableString = new SpannableString(wardName);
        //        spannableString.setSpan(new RelativeSizeSpan(4f), 0, wardName.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        officeNo.setText(spannableString);
        mMainLayoutContent = mRootView.findViewById(R.id.main_layout_content);
        mMainLayoutContentFive = mRootView.findViewById(R.id.main_layout_content_five);
        mNestedScrollView = mRootView.findViewById(R.id.nestedScrollView);

        // : 2020/2/20 直接从mmkv获取缓存的床位列表
        List<P_DoorBed> p_doorBeds = getP_doorBeds();
        updateView(p_doorBeds);
    }

    @NonNull
    private List<P_DoorBed> getP_doorBeds() {
        List<P_DoorBed> p_doorBeds = MMKVUtils.readP_DoorBed2();
        mMainLayoutContent.removeAllViews();
        mMainLayoutContentFive.removeAllViews();
        if (p_doorBeds.size() < 5) {
            mNestedScrollView.setVisibility(View.GONE);
            mMainLayoutContent.setVisibility(View.VISIBLE);
        } else {
            mNestedScrollView.setVisibility(View.VISIBLE);
            mMainLayoutContent.setVisibility(View.GONE);
        }
        return p_doorBeds;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.DoorInfoAndDoorEvent event) {
        List<P_DoorBed> p_doorBeds = getP_doorBeds();
        updateView(p_doorBeds);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.door_main_layout;
    }

    private void updateView(List<P_DoorBed> beds) {
        updateContentView(beds);
        updateBotomView();
    }

    private void updateContentView(List<P_DoorBed> beds) {
        if (beds.size() >= 5) {
            addChildView(beds, R.layout.door_item_three);
        } else if (beds.size() > 3) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) mMainLayoutBom.getLayoutParams();
            params.weight = (float) 0.18;
            mMainLayoutBom.setLayoutParams(params);
            LinearLayout.LayoutParams params1 = (LinearLayout.LayoutParams) mMainLayoutNoti.getLayoutParams();
            params1.height = DisplayUtils.dip2px(mActivity, getResources().getDimension(R.dimen.dimen_140_px));
            mMainLayoutNoti.setLayoutParams(params1);
            addItemView2(beds, R.layout.door_item_threeormore);
        } else if (beds.size() == 3) {
            addItemView2(beds, R.layout.door_item_threeormore);
        } else if (beds.size() == 2) {
            addItemView2(beds, R.layout.door_item_two);
        } else if (beds.size() == 1) {
            addItemView2(beds, R.layout.door_item_one);
        }
    }

    private void addChildView(List<P_DoorBed> beds, int door_item_three) {
        for (int i = 0; i < beds.size(); i++) {
            P_DoorBed bed = beds.get(i);
            View childView = LayoutInflater.from(mActivity).inflate(door_item_three, null);
            TextView textView = childView.findViewById(R.id.item_bedno);
            String bedNO = bed.getBedNO() == null ? "" : bed.getBedNO();
            SpannableString string = new SpannableString(bedNO);
            if (bedNO.length() > 5) {
                string.setSpan(new RelativeSizeSpan(3f), 0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedNO.length() > 4) {
                string.setSpan(new RelativeSizeSpan(3.5f), 0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedNO.length() > 3) {
                string.setSpan(new RelativeSizeSpan(4.5f), 0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedNO.length() > 2) {
                string.setSpan(new RelativeSizeSpan(5.0f), 0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else {
                string.setSpan(new RelativeSizeSpan(5.5f), 0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            if (bed.getLevelColor() != null)
                string.setSpan(new ForegroundColorSpan(Color.parseColor(bed.getLevelColor())),
                        0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            else {
                string.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text005)),
                        0, bedNO.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            }
            textView.setText(string);
            TextView item_name = childView.findViewById(R.id.item_name);
            if (bed.getPatientInfo() != null)
                item_name.setText(P_FindOfficeConfig.FindNameConfigString(P_FindOfficeConfig.OFFICECONFIG.NAMEDISPLAYED,
                        bed.getPatientInfo().getPatientName()));
            String baseUrl = "http://" + Plat.DEFAULT_HOST + ":" + 900 + "/api/resourceCenter";
            if (bed.getNurse() != null) {
                childView.findViewById(R.id.icon_dang_hui).setVisibility(bed.getNurse().isPartyMember() ? View.VISIBLE :
                        View.GONE);
                String url = baseUrl + bed.getNurse().getWorkPhotoUrl();
                ImageView nurseIcon = childView.findViewById(R.id.item_nurse_img);
                Glide.with(mActivity).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nurseIcon);
                String medicalName = bed.getNurse().getMedicalName();
                String position = bed.getNurse().getPosition()==null?"":"("+bed.getNurse().getPosition()+")";
                ((TextView) childView.findViewById(R.id.item_nurse_name)).setText(medicalName+position);
//                nurseIcon.setOnClickListener(v -> loadWebView(3, bed));
            } else {
                childView.findViewById(R.id.icon_dang_hui).setVisibility(View.GONE);
            }

            if (bed.getDoctor() != null) {
                childView.findViewById(R.id.icon_dang_hui2).setVisibility(bed.getDoctor().isPartyMember() ? View.VISIBLE :
                        View.GONE);
                String url = baseUrl + bed.getDoctor().getWorkPhotoUrl();
                ImageView doctorIcon = childView.findViewById(R.id.item_doctor_img);
                Glide.with(mActivity).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_man_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_man_default))
                        .into(doctorIcon);
//                doctorIcon.setOnClickListener(v -> loadWebView(2, bed));
                ((TextView) childView.findViewById(R.id.item_doc_name)).setText(bed.getDoctor().getMedicalName());
            } else {
                childView.findViewById(R.id.icon_dang_hui2).setVisibility(View.GONE);
            }
            mMainLayoutContentFive.addView(childView);
        }
    }

    // : 2019/10/25 获取工作照
    private void addItemView2(List<P_DoorBed> beds, int view) {
        for (P_DoorBed bed : beds) {
            LayoutInflater.from(getContext()).inflate(view, mMainLayoutContent);
            LinearLayout layout = (LinearLayout) mMainLayoutContent.getChildAt(mMainLayoutContent.getChildCount() - 1);
            TextView textView = layout.findViewById(R.id.item_bedno);
            String bedContent = bed.getBedNO();
            SpannableString string = new SpannableString(bedContent);
            if (bedContent.length() > 5) {
                string.setSpan(new RelativeSizeSpan(3f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedContent.length() > 4) {
                string.setSpan(new RelativeSizeSpan(3.5f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedContent.length() > 3) {
                string.setSpan(new RelativeSizeSpan(4.5f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            } else if (bedContent.length() > 2) {
                string.setSpan(new RelativeSizeSpan(5.0f), 0, bedContent.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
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

                RelativeLayout.LayoutParams params =
                        (RelativeLayout.LayoutParams) layout.findViewById(R.id.item_nurse_img).getLayoutParams();
                params.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_5_px));
                layout.findViewById(R.id.item_nurse_img).setLayoutParams(params);
                LinearLayout.LayoutParams params1 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_nurse_txt).getLayoutParams();
                params1.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_20_px));
                layout.findViewById(R.id.item_nurse_txt).setLayoutParams(params1);

                RelativeLayout.LayoutParams params4 =
                        (RelativeLayout.LayoutParams) layout.findViewById(R.id.item_doctor_img).getLayoutParams();
                params4.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_5_px));
                layout.findViewById(R.id.item_doctor_img).setLayoutParams(params4);
                LinearLayout.LayoutParams params5 =
                        (LinearLayout.LayoutParams) layout.findViewById(R.id.item_doctor_txt).getLayoutParams();
                params5.bottomMargin = DisplayUtils.dip2px(getContext(), getResources().getDimension(R.dimen.dimen_20_px));
                layout.findViewById(R.id.item_doctor_txt).setLayoutParams(params5);
            }
            String baseUrl = "http://" + Plat.DEFAULT_HOST + ":" + 900 + "/api/resourceCenter";
            if (bed.getNurse() != null) {
                layout.findViewById(R.id.icon_dang_hui).setVisibility(bed.getNurse().isPartyMember() ? View.VISIBLE :
                        View.GONE);
                String url = baseUrl + bed.getNurse().getWorkPhotoUrl();
                ImageView nurseIcon = (ImageView) layout.findViewById(R.id.item_nurse_img);
                Glide.with(this).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into(nurseIcon);
                String medicalName = bed.getNurse().getMedicalName();
                String position = bed.getNurse().getPosition()==null?"":"("+bed.getNurse().getPosition()+")";
                ((TextView) layout.findViewById(R.id.item_nurse_name)).setText(medicalName+position);
//                nurseIcon.setOnClickListener(v -> {
//                    loadWebView(3, bed);
//                });
            } else {
                layout.findViewById(R.id.icon_dang_hui).setVisibility(View.GONE);
            }

            if (bed.getDoctor() != null) {
                layout.findViewById(R.id.icon_dang_hui2).setVisibility(bed.getDoctor().isPartyMember() ? View.VISIBLE :
                        View.GONE);
                String url = baseUrl + bed.getDoctor().getWorkPhotoUrl();
                ImageView doctorIcon = (ImageView) layout.findViewById(R.id.item_doctor_img);
                Glide.with(this).load(url)
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_man_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_man_default))
                        .into(doctorIcon);
//                doctorIcon.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View v) {
//                        loadWebView(2, bed);
//                    }
//                });
                ((TextView) layout.findViewById(R.id.item_doc_name)).setText(bed.getDoctor().getMedicalName());
            } else {
                layout.findViewById(R.id.icon_dang_hui2).setVisibility(View.GONE);
            }
        }
    }

    private float x1 = 0;
    private float x2 = 0;
    private float y1 = 0;
    private float y2 = 0;

    private void updateBotomView() {
        //医院介绍
        mRootView.findViewById(R.id.main_layout_hospital).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    x1 = event.getX();
                    y1 = event.getY();
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    x2 = event.getX();
                    y2 = event.getY();
                    if (y1 - y2 > 100) {//向上滑
                        EventUtils.postEvent(new Event.GreenLampEvent(true));
                        UIService.getInstance().postPage(DoorPageKey.DoorComing);
                    } else if (y2 - y1 > 100) {
                        //向下滑
                    } else if (x1 - x2 > 100) {
                        //向左滑
                    } else if (x2 - x1 > 100) {
                        //向右滑
                    } else {
                        loadWebView(0, null);
                    }
                }
                return true;
            }
        });
        //科室介绍
        mRootView.findViewById(R.id.main_layout_office).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    x1 = event.getX();
                    y1 = event.getY();
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    x2 = event.getX();
                    y2 = event.getY();
                    if (y1 - y2 > 100) {//向上滑
                        EventUtils.postEvent(new Event.GreenLampEvent(true));
                        UIService.getInstance().postPage(DoorPageKey.DoorComing);
                    } else if (y2 - y1 > 100) {
                        //向下滑
                    } else if (x1 - x2 > 100) {
                        //向左滑
                    } else if (x2 - x1 > 100) {
                        //向右滑
                    } else {
                        loadWebView(1, null);
                    }
                }
                return true;
            }
        });
        //导航
        mRootView.findViewById(R.id.main_layout_nav).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    x1 = event.getX();
                    y1 = event.getY();
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    x2 = event.getX();
                    y2 = event.getY();
                    if (y1 - y2 > 100) {//向上滑
                        EventUtils.postEvent(new Event.GreenLampEvent(true));
                        UIService.getInstance().postPage(DoorPageKey.DoorComing);
                    } else if (y2 - y1 > 100) {
                        //向下滑
                    } else if (x1 - x2 > 100) {
                        //向左滑
                    } else if (x2 - x1 > 100) {
                        //向右滑
                    } else {
                        Call<RCRespone.GetOfficeNavigationRes> call = HttpRestCloudService.GetOfficeNavigation(Plat.OFFICEID);
                        call.enqueue(new Callback<RCRespone.GetOfficeNavigationRes>() {
                            @Override
                            public void onResponse(Call<RCRespone.GetOfficeNavigationRes> call,
                                                   Response<RCRespone.GetOfficeNavigationRes> response) {
                                RCRespone.GetOfficeNavigationRes body = response.body();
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
                    }
                }
                return true;
            }
        });
        //患者自评小程序
        mRootView.findViewById(R.id.main_layout_notice).setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    x1 = event.getX();
                    y1 = event.getY();
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    x2 = event.getX();
                    y2 = event.getY();
                    if (y1 - y2 > 100) {//向上滑
                        EventUtils.postEvent(new Event.GreenLampEvent(true));
                        UIService.getInstance().postPage(DoorPageKey.DoorComing);
                    } else if (y2 - y1 > 100) {
                        //向下滑
                    } else if (x1 - x2 > 100) {
                        //向左滑
                    } else if (x2 - x1 > 100) {
                        //向右滑
                    } else {
                        UIService.getInstance().postPage(DoorPageKey.DoorQRCode);
                    }
                }
                return true;
            }
        });

        if (mUpdateQRCodeSubscribe == null) {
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
        String dynamicTimeString = format.format(new Date(mServerTime));
        //        ToastUtils.show(dynamicTimeString, Toast.LENGTH_SHORT);
        VLog.e("更新了二维码: " + dynamicTimeString);
        //设置二维码内容
        String content = Plat.WARDNAME + "|" + dynamicTimeString;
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
        // 获取缓存的简介信息
        P_DoorIntro doorIntro = MMKVUtils.readP_DoorIntroList(String.valueOf(DisplayType)).get(0);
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
            }

        }
    }
}
