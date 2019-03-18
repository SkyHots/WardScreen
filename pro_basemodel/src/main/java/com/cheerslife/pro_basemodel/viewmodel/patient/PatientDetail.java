package com.cheerslife.pro_basemodel.viewmodel.patient;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;

import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;


/**
 * Author:rent
 * date:2018/11/30
 * des:
 */
public class PatientDetail {
    public P_Patient patient;
    public P_PatientCost cost;
    public C_Patient patientItem;


    public SpannableString getBedText(Context context) {
        if (patient == null || StringUtils.isNullOrEmpty(patient.getBedNO()))
            return new SpannableString("");
        short index = (short) patient.getBedNO().indexOf("床");
        short end;
        SpannableString text;
        if (index > 0) {
            end = index;
            text = new SpannableString(patient.getBedNO());
        } else {
            end = (short) patient.getBedNO().length();
            text = new SpannableString(patient.getBedNO() + " 床");
        }

        text.setSpan(new RelativeSizeSpan(2.2f), 0, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(context.getResources().getColor(com.cheerslife.ui.R.color.libui_text06, null)),
                end, text.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);

        return text;
    }

    public SpannableString getNameAndSex(Context context) {
        StringBuilder builder = new StringBuilder();
        builder.append(patient.getPatientName() + "\n");
        short sizeEnd = (short) builder.length();
        builder.append(patient.getGender() + "  ");
        short start = (short) builder.length();
        builder.append(patient.getAge());
        SpannableString text = new SpannableString(builder.toString());

        text.setSpan(new RelativeSizeSpan(1.4f), 0, sizeEnd, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(context.getResources().getColor(com.cheerslife.ui.R.color.libui_text06, null)),
                start, text.length(), Spannable.SPAN_INCLUSIVE_EXCLUSIVE);

        return text;
    }

    public SpannableString getRuzhi(Context context) {
        StringBuilder builder = new StringBuilder();
        builder.append("入院第: ");
        short start = (short) builder.length();
        if (patient.getEnterHospitalDate() != null)
            builder.append(TimeUtils.getDaysBeforeNow(patient.getEnterHospitalDate())+1);
        else
            builder.append("0");
        short end = (short) builder.length();
        builder.append(" 天");
        SpannableString spannableString = new SpannableString(builder.toString());
        spannableString.setSpan(new RelativeSizeSpan(1.8f), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    public SpannableString getLevel(Context context) {
        StringBuilder builder = new StringBuilder();
        builder.append("护理等级:  ");
        short start = (short) builder.length();
        builder.append(patient.getNurseLevel());
        short end = (short) builder.length();
        SpannableString spannableString = new SpannableString(builder.toString());
        spannableString.setSpan(new RelativeSizeSpan(1.6f), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    public SpannableString getSick(Context context) {
        StringBuilder builder = new StringBuilder();
        builder.append("病情状况: ");
        short start = (short) builder.length();
        builder.append(patient.getPatientCondition() == null ? "无" : patient.getPatientCondition());
        short end = (short) builder.length();
        SpannableString spannableString = new SpannableString(builder.toString());
        spannableString.setSpan(new RelativeSizeSpan(1.0f), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    public SpannableString getFoodStatus(Context context) {
        StringBuilder builder = new StringBuilder();
        builder.append("饮食情况: ");
        short start = (short) builder.length();
        builder.append(isForBidFood() ? "禁饮食" : "无");
        short end = (short) builder.length();
        SpannableString spannableString = new SpannableString(builder.toString());
        spannableString.setSpan(new RelativeSizeSpan(1.0f), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

    //是否禁饮食
    public boolean isForBidFood() {
        P_PatientEvent event = Plat.getRealm().where(P_PatientEvent.class)
                .equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosTimes", patient.getInHosTimes())
                .equalTo("OfficeID", patient.getOfficeID())
                .equalTo("EventName", "饮食")
                .equalTo("EventContent", "禁饮食")
                .equalTo("isNew", true).findFirst();
        if (event != null)
            return true;
        else
            return false;
    }


}
