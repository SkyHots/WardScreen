package com.cheerslife.tv.pro_education.pojos.own;

import android.os.Parcel;
import android.os.Parcelable;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.utils.StringUtils;

/**
 * Author:rent
 * date:2018/12/1
 * des:
 */
public class EducationItem implements Parcelable {
    public P_NurseEdu edu;
    public P_Doctor doctor;

    public String getFileImg() {
        if (edu == null)
            return " ";
        if (StringUtils.isBlank(edu.getImg()))
            return " ";
        return String.format("http://%s:%s", Plat.DEFAULT_HOST, Plat.DEFAULT_PORT) + edu.getImg();
    }

    public String getDocImg() {
        if (doctor == null)
            return " ";
        if (StringUtils.isBlank(doctor.getWorkPhoto()))
            return " ";
        return String.format("http://%s:%s", Plat.DEFAULT_HOST, Plat.DEFAULT_PORT) + doctor.getWorkPhoto();
    }

    public String getTitle() {
        if (edu == null)
            return " ";
        if (StringUtils.isBlank(edu.getTitle()))
            return " ";
        return edu.getTitle();
    }

    public int iconName() {
        int iconres = 0;
        if (edu == null || StringUtils.isBlank(edu.getUrl()))
            return iconres;
        String[] str = edu.getUrl().split("\\.");
        if (str[1] == null)
            return iconres;
        if (str[1].contains("doc")) {
            iconres = com.cheerslife.ui.R.string.libui_doc;
        } else if (str[1].contains("ppt")) {
            iconres = com.cheerslife.ui.R.string.libui_ppt;
        } else if (str[1].contains("pdf")) {
            iconres = com.cheerslife.ui.R.string.libui_pdf;
        } else {
            iconres = com.cheerslife.ui.R.string.libui_vide0;
        }
        return iconres;
    }

    public String getClassification() {
        if (edu == null)
            return " ";
        return edu.getClassification() != null ? edu.getClassification() : " ";
    }

    public String getEducationScope() {
        if (edu == null)
            return " ";
        return edu.getEducationScope() != null ? edu.getEducationScope() : " ";
    }

    public String getDocNmae() {
        if (doctor == null)
            return " ";
        return doctor.getName() != null ? doctor.getName() : " ";
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(edu);
        dest.writeValue(doctor);
    }

    public EducationItem() {
    }

    protected EducationItem(Parcel in) {
    }

    public static final Creator<EducationItem> CREATOR = new Creator<EducationItem>() {
        @Override
        public EducationItem createFromParcel(Parcel in) {
            return new EducationItem(in);
        }

        @Override
        public EducationItem[] newArray(int size) {
            return new EducationItem[size];
        }
    };
}
