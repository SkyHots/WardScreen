package com.cheerslife.pro_bed.page;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.View;
import android.view.ViewStub;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.ui.view.ExtWebView;
import com.cheerslife.utils.StringUtils;

import java.util.List;

import retrofit2.Call;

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

        P_DoorBed doorBed = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO).equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();

        if (doorBed.getDoctor() != null && StringUtils.isNotBlank(doorBed.getDoctor().getMedicalInfoID())) {
            Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "2");
            call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(null) {
                @Override
                protected boolean afterSuccess(RCRespone.GetIntroInfoRes result) {
                    if (result.DATA != null && result.DATA.size() > 0) {
                        P_DoorIntro doorIntro = result.DATA.get(0);
                        String url = doorIntro.getUrl();
                        if (StringUtils.isNotBlank(url)) {
                            StringBuilder str = new StringBuilder(url);
                            str.append("?OfficeID=");
                            str.append(Plat.OFFICEID).append("&")
                                    .append("staffType=").append("医生")
                                    .append("&").append("StaffID=")
                                    .append(doorBed.getDoctor().getMedicalInfoID());
                            intro_bed_maindoc.loadUrl("http://www.51cto.com/");
                        }
                    }
                    return super.afterSuccess(result);
                }
            });
        }
        if (doorBed.getNurse() != null && StringUtils.isNotBlank(doorBed.getNurse().getMedicalInfoID())) {
            Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "3");
            call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(null) {
                @Override
                protected boolean afterSuccess(RCRespone.GetIntroInfoRes result) {
                    if (result.DATA != null && result.DATA.size() > 0) {
                        P_DoorIntro doorIntro = result.DATA.get(0);
                        String url = doorIntro.getUrl();
                        if (StringUtils.isNotBlank(url)) {
                            StringBuilder str = new StringBuilder(url);
                            str.append("?OfficeID=");
                            str.append(Plat.OFFICEID).append("&")
                                    .append("staffType=").append("护士")
                                    .append("&").append("StaffID=")
                                    .append(doorBed.getNurse().getMedicalInfoID());
                            intro_bed_mainnurse.loadUrl("www.baidu.com");
                        }
                    }
                    return super.afterSuccess(result);
                }
            });
        }


        Call<RCRespone.GetIntroInfoRes> call = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "0");
        call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(null) {
            @Override
            protected boolean afterSuccess(RCRespone.GetIntroInfoRes result) {
                if (result.DATA != null && result.DATA.size() > 0) {
                    P_DoorIntro doorIntro = result.DATA.get(0);
                    String url = doorIntro.getUrl();
                    if (StringUtils.isNotBlank(url)) {
                        intro_bed_hospital.loadUrl("www.sougou.com");
                    }
                }
                return super.afterSuccess(result);
            }
        });

        Call<RCRespone.GetIntroInfoRes> call1 = HttpRestCloudService.getInstance().GetDisplayUrl("Bedhead", "1");
        call1.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(null) {
            @Override
            protected boolean afterSuccess(RCRespone.GetIntroInfoRes result) {
                if (result.DATA != null && result.DATA.size() > 0) {
                    P_DoorIntro doorIntro = result.DATA.get(0);
                    String url = doorIntro.getUrl();
                    if (StringUtils.isNotBlank(url)) {
                        intro_bed_office.loadUrl("http://www.tencent.com/");
                    }
                }
                return super.afterSuccess(result);
            }
        });
        mRootView.findViewById(R.id.proedu_close).setOnClickListener(v -> UIService.getInstance().returnHome());
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_hospitalintro_page;
    }


}
