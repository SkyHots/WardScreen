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
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.utils.DownloadUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.pro_basemodel.viewmodel.patient.PatientViewModel;
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.pro_door.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.api.DisplayUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.yzq.zxinglibrary.encode.CodeCreator;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import butterknife.ButterKnife;

import static com.cheerslife.utils.api.TimeUtils.SDF_HOUR_MINITES;

/**
 * Author:rent
 * date:2019/3/18
 * des:
 */
public class DoorMainPage extends BaseFragment {

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.e("DoorMainPage", "onDestroyView: ");
        PatientViewModel patientViewModel = ViewModelProviders.of(getActivity()).get(PatientViewModel.class);
        patientViewModel.getPatients().removeObservers(this);
    }

    // TODO: 2019/8/9 请求查看是否有更新
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.MinuteTimeEvent event) {
        main_time = mRootView.findViewById(R.id.main_time);
        main_time.setText(TimeUtils.getNowFormatTime(SDF_HOUR_MINITES));

        update();

        /*String s = "cheerslife.wardscreen-Ver1.0.0.0.apk";
        String result = s.substring(s.indexOf("Ver") + 3, s.indexOf(".apk"));
        Log.e("Door", "result: " + result);*/
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        flag = false;
        Log.e("DoorMainPage", "onCreate: ");
    }

    private boolean flag;

    // TODO: 2019/8/9
    public void update() {
        if (!flag) {
            Log.e("Tag", "update: 开始更新软件");
            flag = true;
            DownloadUtils downloadUtils = new DownloadUtils(getActivity());
            /*String url = "http://p.gdown.baidu" +
                    ".com" +
                    "/120253099b034cdabe6a284182402b252e43e750eeba90017cd3b9a8f20d1413bbccfbeec10b0263e4a6aa6d93f346ed59059fd03" +
                    "e8553294dd4e14dc8d793105b3109547b8e04f8d35db7e61d4253259e1c4254f8323d77a841b59858f206365e0534141d943897fe4" +
                    "7289e829981044aab6849ed46593c98e1b22eed9b6a62e6479ce8ed18f193b8420f96f1a4d67c";*/
            /*String url = "http://b.xiazaicc.com/apk2/apkccsaaqprov9.3.1_downcc.com.apk";
            downloadUtils.downloadAPK(url, "apkccsaaqprov9.3.1_downcc.com.apk");*/

            /*String baidu = "http://route.showapi.com/1706-1";
            Call<VersionAndApk> call = HttpRestCloudService.getInstance().GetVersionAndApk(baidu);
            call.enqueue(new Callback<VersionAndApk>() {
                @Override
                public void onResponse(Call<VersionAndApk> call,
                                       Response<VersionAndApk> response) {
                        Log.e("baidu", "update: 获取百度成功了" + response.body().toString());
                }

                @Override
                public void onFailure(Call<VersionAndApk> call, Throwable t) {
                    Log.e("baidu", "update: 获取百度失败了" + t.getMessage());
                }
            });*/
        }
    }

    TextView door_main_office_num;
    TextView main_wardname, main_time;
    LinearLayout main_layout_content;
    LinearLayout main_layout_bom;
    FrameLayout main_layout_noti;

    @Override
    protected void initWidget() {
        if (!mRootView.isInEditMode()) {
            mBinder = ButterKnife.bind(DoorMainPage.this, mRootView);
        }
        door_main_office_num = mRootView.findViewById(R.id.door_main_office_num);
        main_wardname = mRootView.findViewById(R.id.main_wardname);
        main_time = mRootView.findViewById(R.id.main_time);
        main_time.setText(TimeUtils.getNowFormatTime(SDF_HOUR_MINITES));
        main_time.setOnClickListener(v -> {
            if (ButtonUtils.isButtonClickTimes(v, (short) 10, 5 * 1000)) {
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

    private void addItemView2(List<P_DoorBed> beds, int view) {
        for (P_DoorBed bed : beds) {
            LayoutInflater.from(getContext()).inflate(view, main_layout_content);
            LinearLayout layout = (LinearLayout) main_layout_content.getChildAt(main_layout_content.getChildCount() - 1);
            TextView textView = layout.findViewById(R.id.item_bedno);
            String bedContent = bed.getBedNO() + "床";
            SpannableString string = new SpannableString(bedContent);
            string.setSpan(new RelativeSizeSpan(3.5f), 0, bedContent.indexOf("床"), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            if (bed.getLevelColor() != null)
                string.setSpan(new ForegroundColorSpan(Color.parseColor(bed.getLevelColor())),
                        0, bedContent.indexOf("床"), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
            else {
                string.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.libui_text005)),
                        0, bedContent.indexOf("床"), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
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
            if (bed.getNurse() != null) {
                Glide.with(this).load(bed.getNurse().getWorkPhotoUrl())
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_mandoctor_default))
                        .into((ImageView) layout.findViewById(R.id.item_nurse_img));
                ((TextView) layout.findViewById(R.id.item_nurse_name)).setText(bed.getNurse().getMedicalName());
            }

            if (bed.getDoctor() != null) {
                Glide.with(this).load(bed.getDoctor().getWorkPhotoUrl())
                        .apply(new RequestOptions().placeholder(com.cheerslife.lib_common.R.mipmap.lib_com_man_default)
                                .error(com.cheerslife.lib_common.R.mipmap.lib_com_man_default))
                        .into((ImageView) layout.findViewById(R.id.item_doctor_img));
                ((TextView) layout.findViewById(R.id.item_doc_name)).setText(bed.getDoctor().getMedicalName());
            }
        }
    }

    private void updateBotomView() {
        mRootView.findViewById(R.id.main_layout_hospital).setOnClickListener(view -> loadWebView(0));
        mRootView.findViewById(R.id.main_layout_office).setOnClickListener(view -> loadWebView(1));
        mRootView.findViewById(R.id.main_layout_nav).setOnClickListener(view -> loadWebView(2));
        //        mRootView.findViewById(R.id.main_layout_notice).setOnClickListener(view -> loadWebView(4));
        ImageView zingCode = mRootView.findViewById(R.id.iv_zing_code);

        zingCode.setImageBitmap(generateCode());

    }

    private Bitmap generateCode() {
        //设置二维码内容
        String context = "我爱你中国！";
        return CodeCreator.createQRCode(context, 400, 400, null);
    }

    private void loadWebView(int DisplayType) {
        P_DoorIntro doorIntro = Plat.getRealm().where(P_DoorIntro.class).equalTo("DisplayType", DisplayType).findFirst();
        if (doorIntro != null) {
            Bundle bundle = new Bundle();
            bundle.putString("URL", doorIntro.getUrl());
            UIService.getInstance().postPage(DoorPageKey.DoorIntro, bundle);
        }
    }
}
