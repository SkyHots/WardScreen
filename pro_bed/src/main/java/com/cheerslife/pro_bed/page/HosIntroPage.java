package com.cheerslife.pro_bed.page;

import android.graphics.Color;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.ExtWebView;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Author:rent
 * date:2019/7/16
 * des:
 */
public class HosIntroPage extends BaseFragment {
    private View.OnClickListener listener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            LinearLayout layout = (LinearLayout) v.getParent();
            for (int index = 0; index < layout.getChildCount(); index++) {
                View view = layout.getChildAt(index);
                if (view instanceof TextView) {
                    if (v == view) {
                        ((TextView) view).setTextColor(Color.parseColor("#0086CD"));
                        if (view.getTag() != null)
                            ((View) view.getTag()).setVisibility(View.VISIBLE);
                    } else {
                        ((TextView) view).setTextColor(getResources().getColor(R.color.libui_White));
                        if (view.getTag() != null)
                            ((View) view.getTag()).setVisibility(View.GONE);
                    }
                }
            }
        }
    };
    ExtWebView intro_bed_maindoc, intro_bed_mainnurse, intro_bed_hospital, intro_bed_office, intro_bed_evaluation;

    @Override
    protected void initWidget() {
        intro_bed_maindoc = mRootView.findViewById(R.id.intro_bed_maindoc);
        intro_bed_mainnurse = mRootView.findViewById(R.id.intro_bed_mainnurse);
        intro_bed_hospital = mRootView.findViewById(R.id.intro_bed_hospital);
        intro_bed_office = mRootView.findViewById(R.id.intro_bed_office);
        intro_bed_evaluation = mRootView.findViewById(R.id.intro_bed_evaluation);
        mRootView.findViewById(R.id.hospital_beddoc).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_beddoc).setTag(intro_bed_maindoc);

        mRootView.findViewById(R.id.hospital_bednurse).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_bednurse).setTag(intro_bed_mainnurse);

        mRootView.findViewById(R.id.hospital_hosintro).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_hosintro).setTag(intro_bed_hospital);

        mRootView.findViewById(R.id.hospital_introoffice).setOnClickListener(listener);
        mRootView.findViewById(R.id.hospital_introoffice).setTag(intro_bed_office);
        mRootView.findViewById(R.id.hospital_eva).setOnClickListener(listener);

        P_DoorBed doorBed = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO).equalTo("OFFWARD",
                Plat.OFFICEID + Plat.WARDID).findFirst();
        VLog.e("getDoctor", doorBed.getDoctor().toString());
        VLog.e("getDoctor", doorBed.getDoctor().getMedicalInfoID());

        if (doorBed.getDoctor() != null && StringUtils.isNotBlank(doorBed.getDoctor().getMedicalInfoID())) {
            Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "2");
            call.enqueue(new Callback<RCRespone.GetIntroInfoRes>() {
                @Override
                public void onResponse(Call<RCRespone.GetIntroInfoRes> call, Response<RCRespone.GetIntroInfoRes> response) {
                    VLog.e(TAG, "主治医生成功: ");
                    if (response.body().DATA != null && response.body().DATA.size() > 0) {
                        P_DoorIntro doorIntro = response.body().DATA.get(0);
                        String url = doorIntro.getUrl();
                        VLog.e(TAG, "主治医生url: " + url);
                        if (StringUtils.isNotBlank(url)) {
                            StringBuilder str = new StringBuilder(url);
                            str.append("?OfficeID=");
                            str.append(Plat.OFFICEID).append("&")
                                    .append("staffType=").append("医生")
                                    .append("&").append("StaffID=")
                                    .append(doorBed.getDoctor().getMedicalInfoID());
                            intro_bed_maindoc.loadUrl(str.toString());
                        }else {
                            intro_bed_maindoc.loadUrl("http://www.51cto.com/");
                        }
                    }
                }

                @Override
                public void onFailure(Call<RCRespone.GetIntroInfoRes> call, Throwable t) {
                    VLog.e(TAG, "主治医生出错: " + t.getMessage());
                }
            });
        }
        if (doorBed.getNurse() != null && StringUtils.isNotBlank(doorBed.getNurse().getMedicalInfoID())) {
            Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "3");
            call.enqueue(new Callback<RCRespone.GetIntroInfoRes>() {
                @Override
                public void onResponse(Call<RCRespone.GetIntroInfoRes> call, Response<RCRespone.GetIntroInfoRes> response) {
                    RCRespone.GetIntroInfoRes result = response.body();
                    if (result.DATA != null && result.DATA.size() > 0) {
                        P_DoorIntro doorIntro = result.DATA.get(0);
                        String url = doorIntro.getUrl();
                        VLog.e(TAG, "管床护士url: " + url);
                        if (StringUtils.isNotBlank(url)) {
                            StringBuilder str = new StringBuilder(url);
                            str.append("?OfficeID=");
                            str.append(Plat.OFFICEID).append("&")
                                    .append("staffType=").append("护士")
                                    .append("&").append("StaffID=")
                                    .append(doorBed.getNurse().getMedicalInfoID());
                            intro_bed_mainnurse.loadUrl(str.toString());
                        }else {
                            intro_bed_mainnurse.loadUrl("http://www.baidu.com/");
                        }
                    }
                }

                @Override
                public void onFailure(Call<RCRespone.GetIntroInfoRes> call, Throwable t) {
                    VLog.e(TAG, "管床护士出错: " + t.getMessage());
                }
            });
        }


        Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "0");
        call.enqueue(new Callback<RCRespone.GetIntroInfoRes>() {
            @Override
            public void onResponse(Call<RCRespone.GetIntroInfoRes> call, Response<RCRespone.GetIntroInfoRes> response) {
                RCRespone.GetIntroInfoRes result = response.body();
                if (result.DATA != null && result.DATA.size() > 0) {
                    P_DoorIntro doorIntro = result.DATA.get(0);
                    String url = doorIntro.getUrl();
                    VLog.e(TAG, "医院简介url: " + url);
                    if (StringUtils.isNotBlank(url)) {
                        intro_bed_hospital.loadUrl(url);
                    }else {
                        intro_bed_hospital.loadUrl("http://www.sougou.com/");
                    }
                }
            }

            @Override
            public void onFailure(Call<RCRespone.GetIntroInfoRes> call, Throwable t) {
                VLog.e(TAG, "医院简介出错: " + t.getMessage());
            }
        });

        Call<RCRespone.GetIntroInfoRes> call1 = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "1");
        call1.enqueue(new Callback<RCRespone.GetIntroInfoRes>() {
            @Override
            public void onResponse(Call<RCRespone.GetIntroInfoRes> call, Response<RCRespone.GetIntroInfoRes> response) {
                RCRespone.GetIntroInfoRes result = response.body();
                if (result.DATA != null && result.DATA.size() > 0) {
                    P_DoorIntro doorIntro = result.DATA.get(0);
                    String url = doorIntro.getUrl();
                    VLog.e(TAG, "科室介绍url: " + url);
                    if (StringUtils.isNotBlank(url)) {
                        intro_bed_office.loadUrl(url);
                    }else {
                        intro_bed_office.loadUrl("http://www.tencent.com/");
                    }
                }
            }

            @Override
            public void onFailure(Call<RCRespone.GetIntroInfoRes> call, Throwable t) {
                VLog.e(TAG, "科室介绍出错: " + t.getMessage());
            }
        });
        mRootView.findViewById(R.id.proedu_close).setOnClickListener(v -> UIService.getInstance().returnHome());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_hospitalintro_page;
    }


}
