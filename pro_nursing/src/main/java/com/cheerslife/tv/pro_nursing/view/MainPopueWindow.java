package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.tv.pro_nursing.NursePageKey;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Calendar;
import java.util.List;

/**
 * Author:rent
 * date:2018/12/26
 * des:
 */
public class MainPopueWindow {

    public static MainPopueWindow show(Context ctx, View view, int UUID, NurseItem.NurseItemContent itemContent, NurseItemViewModel viewModel) {
        return new MainPopueWindow(ctx, view, UUID, itemContent, viewModel);
    }

    private Context mCtx;

    PopupWindow popupWindow;
    View destView;
    NurseItem.NurseItemInterface itemContent;
    LayoutInflater inflater;
    NurseItemViewModel viewModel;

    MainPopueWindow(Context ctx, View dest, int UUID, NurseItem.NurseItemInterface item, NurseItemViewModel viewModel) {
        EventUtils.regist(this);
        this.viewModel = viewModel;
        mCtx = ctx;
        inflater = LayoutInflater.from(mCtx);
        destView = dest;
        itemContent = item;
        popupWindow = new PopupWindow(initView(mCtx),
                (int) ctx.getResources().getDimension(R.dimen.dimen_175_px),
                LinearLayout.LayoutParams.WRAP_CONTENT, true);
//        popupWindow.showAsDropDown(destView);
        popupWindow.setOnDismissListener(() -> EventUtils.unregist(MainPopueWindow.this));
        EventUtils.postEvent(new Event.PatientDetailRequest(UUID));
    }

    private View initView(Context context) {
        View contentView = LayoutInflater.from(context).inflate(
                R.layout.nurse_popuewindow, null);
        popue_line = contentView.findViewById(R.id.popue_line);
        popue_desc = contentView.findViewById(R.id.popue_desc);
        popue_ruke = contentView.findViewById(R.id.popue_ruke);
        popue_nursedesc = contentView.findViewById(R.id.popue_nursedesc);
        popue_costtype = contentView.findViewById(R.id.popue_costtype);
        popue_doc = contentView.findViewById(R.id.popue_doc);
        popue_showdetail = contentView.findViewById(R.id.popue_showdetail);
        popue_nurselinear = contentView.findViewById(R.id.popue_nurselinear);
        popue_gradlayout = contentView.findViewById(R.id.popue_gradlayout);
        popue_gtimer = contentView.findViewById(R.id.popue_gtimer);
        wheelview_hour = contentView.findViewById(R.id.wheelview_hour);
        wheelview_min = contentView.findViewById(R.id.wheelview_min);
        add = contentView.findViewById(R.id.add);
        del = contentView.findViewById(R.id.del);
        return contentView;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.PatientDetailRespone event) {
        this.patient = event.patient;
        String str = patient.getDescription();
        this.cost = event.cost;
        this.patientItem = event.patientItem;
        update();
    }

    P_Patient patient;
    P_PatientCost cost;
    C_Patient patientItem;

    TextView popue_line, popue_desc, popue_ruke, popue_nursedesc, popue_costtype, popue_doc, popue_showdetail, add, del;
    LinearLayout popue_nurselinear;
    GridLayout popue_gradlayout;
    LinearLayout popue_gtimer;
    NumberPicker wheelview_hour, wheelview_min;

    private void update() {
        Resources res = mCtx.getResources();
        StringBuffer str = new StringBuffer();
        str.append(patient.getBedNO());
        int n1 = str.length();
        if (str.lastIndexOf("床") == str.length() - 1) {
            str.append("  ");
            n1--;
        } else
            str.append("床  ");

        int n2 = str.length();
        str.append(patient.getPatientName());
        int n3 = str.length();
        str.append("  " + TimeUtils.getAge(patient.getBirthday()) + "  " + patient.getGender() + "  " + patient.getInHosID());
        SpannableString spannableString = new SpannableString(str);
        spannableString.setSpan(new RelativeSizeSpan(1.4f), 0, n1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new ForegroundColorSpan(res.getColor(R.color.libui_102, null)), 0, n1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new RelativeSizeSpan(1.4f), n2, n3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        spannableString.setSpan(new ForegroundColorSpan(res.getColor(R.color.libui_102, null)), n2, n3, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        popue_line.setText(spannableString);
        popue_desc.setText(patient.getDiagnosis());
        try {
            popue_ruke.setText("入科时间: " + TimeUtils.SDF_DATE.format(patient.getInHosDate()));
        } catch (Exception e) {
            popue_ruke.setText("入科时间: ");
        }
        StringBuffer descContent = new StringBuffer();
        String perId = itemContent.getSubId();
        if (perId != null) {
            for (C_Patient.PlanPatientItem item : patientItem.items) {
                if (perId.equals(item.itemRecord.getPeriodID())) {
                    for (P_NurseItemRecordDetail detail : item.itemRecordDetail) {
                        if (StringUtils.isNotBlank(detail.getDetailContent())) {
                            descContent.append(detail.getDetailContent().replace("\n", "") + "\n");
                        }
                    }
                    GridLayout.LayoutParams params=new GridLayout.LayoutParams();
                    params.setMargins(15,0,0,0);
                    for (P_RemindData remindData : item.itemExeRecord) {
                        TextView textView = new TextView(mCtx);
                        textView.setTextColor(res.getColor(R.color.libui_text003, null));
                        textView.setTextSize(16);
                        textView.setText(remindData.getTimeRange());
                        textView.setLayoutParams(params);
                    }
                    break;
                }
            }
        }


        popue_nursedesc.setText(descContent.substring(0, descContent.length() - 2));
        if (cost != null)
            popue_costtype.setText(cost.getMedicalInsuranceType());
        popue_doc.setText("责任医生:" + patient.getDoctor() + "  责任护士:" + patient.getNurse());

        popue_showdetail.setOnClickListener(v -> {
            popupWindow.dismiss();
            Bundle bundle = new Bundle();
            bundle.putInt("patientID", patient.getUUID());
            UIService.getInstance().postPage(NursePageKey.PatientDetailPage, bundle);

        });
        popue_nurselinear.setOnClickListener(v -> {
            add.setVisibility(View.VISIBLE);
            del.setVisibility(View.VISIBLE);
            popue_nurselinear.setVisibility(View.GONE);
            popue_gradlayout.setVisibility(View.GONE);
            wheelview_hour.setVisibility(View.VISIBLE);
            wheelview_min.setVisibility(View.VISIBLE);
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(TimeUtils.getNowTime());
            int cur_hour = calendar.get(Calendar.HOUR_OF_DAY);
            int cur_min = calendar.get(Calendar.MINUTE);
            wheelview_hour.setMinValue(cur_hour);
            wheelview_hour.setMaxValue(23);
            wheelview_min.setMinValue(0);
            wheelview_min.setMaxValue(59);

        });

        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int hour = wheelview_hour.getValue();
                int min = wheelview_min.getValue();
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, min);

                viewModel.addRemindData(patient.getInHosID(), patient.getInHosTimes()
                        , itemContent.getItemId(), itemContent.getSubId(), calendar.getTime(),
                        TimeUtils.SDF_HOUR_MINITES.format(calendar.getTime()), new Callback<List<P_RemindData>>() {

                            @Override
                            public void onSuccess(List<P_RemindData> p_remindData) {

                            }

                            @Override
                            public void onFailure(Throwable t) {
                                ToastUtils.showShort(new String("添加失败"));
                            }
                        });
            }
        });

        del.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                add.setVisibility(View.GONE);
                del.setVisibility(View.GONE);
                popue_nurselinear.setVisibility(View.VISIBLE);
                popue_nurselinear.setVisibility(View.VISIBLE);
                popue_gradlayout.setVisibility(View.VISIBLE);
                wheelview_hour.setVisibility(View.GONE);
                wheelview_min.setVisibility(View.GONE);
            }
        });


        popupWindow.showAsDropDown(destView);
    }


}
