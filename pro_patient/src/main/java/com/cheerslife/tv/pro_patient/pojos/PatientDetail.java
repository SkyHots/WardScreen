package com.cheerslife.tv.pro_patient.pojos;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;

import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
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
        builder.append(String.valueOf(TimeUtils.getAge(patient.getBirthday())) + "岁");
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
        builder.append(TimeUtils.getDaysBeforeNow(patient.getEnterHospitalDate()));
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
        builder.append(patient.getPatientCondition());
        short end = (short) builder.length();
        SpannableString spannableString = new SpannableString(builder.toString());
        spannableString.setSpan(new RelativeSizeSpan(1.0f), start, end, Spannable.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }
}
