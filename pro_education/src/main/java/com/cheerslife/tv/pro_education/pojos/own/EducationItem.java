package com.cheerslife.tv.pro_education.pojos.own;

import android.content.Intent;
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
 * des: 前端数据加工类
 */
public class EducationItem implements Parcelable {
    public P_NurseEdu edu;
    public P_Doctor doctor;

    public String getEducationID() {
        if (edu == null)
            return "";
        if (StringUtils.isBlank(edu.getEducationID()))
            return "";
        return edu.getEducationID();
    }


    public String getFileImg() {
        if (edu == null)
            return " ";
        if (StringUtils.isBlank(edu.getImg()))
            return " ";
        return edu.getImg();
    }

    public short getPraiseTimes() {
        if (edu == null)
            return 0;
        return edu.getPraiseTimes();
    }

    public String getUrl() {
        if (edu == null)
            return "";
        if (StringUtils.isBlank(edu.getUrl()))
            return "";
        return edu.getUrl();
    }

    public int getFileType() {
        if (edu == null)
            return 0;
        if (StringUtils.isBlank(edu.getFileType()))
            return 0;
        return Integer.parseInt(edu.getFileType());
    }

    public short getBrowseTimes() {
        if (edu == null)
            return 0;
        return edu.getBrowseTimes();
    }

    public String getDocImg() {
        if (doctor == null)
            return " ";
        if (StringUtils.isBlank(doctor.getWorkPhoto()))
            return " ";
        return doctor.getWorkPhoto();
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
        try {

        } catch (Exception e) {
            return iconres;
        }
        String str = edu.getUrl().subSequence(edu.getUrl().lastIndexOf(".") + 1, edu.getUrl().length()).toString();
        if (str == null)
            return iconres;
        if (str.contains("doc")) {
            iconres = com.cheerslife.ui.R.string.libui_doc;
        } else if (str.contains("ppt")) {
            iconres = com.cheerslife.ui.R.string.libui_ppt;
        } else if (str.contains("pdf")) {
            iconres = com.cheerslife.ui.R.string.libui_pdf;
        } else if (str.contains("xls") || str.contains("xps")) {
            iconres = com.cheerslife.ui.R.string.libui_doc;
        } else if ("mp4".equalsIgnoreCase(str) || "rmvb".equalsIgnoreCase(str)
                || "flv".equalsIgnoreCase(str) || "mkv".equalsIgnoreCase(str)
                || "vob".equalsIgnoreCase(str) || "mpg".equalsIgnoreCase(str)) {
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


    public boolean isDoc() {
        if (edu == null || StringUtils.isBlank(edu.getUrl()))
            return false;
        String[] str = edu.getUrl().split("\\.");
        if (str.length > 0) {
            if (str[str.length - 1] == null)
                return false;
            if (str[str.length - 1].contains("doc")) {
                return true;
            }
            if (!isPPT() && !isPdf() && !isMp4()) {
                return true;
            }
        }
        return false;
    }


    public boolean isPPT() {
        if (edu == null || StringUtils.isBlank(edu.getUrl()))
            return false;
        String[] str = edu.getUrl().split("\\.");
        if (str.length > 0) {
            if (str[str.length - 1] == null)
                return false;
            if (str[str.length - 1].contains("ppt")) {
                return true;
            }
        }
        return false;
    }

    public boolean isPdf() {
        if (edu == null || StringUtils.isBlank(edu.getUrl()))
            return false;
        String[] str = edu.getUrl().split("\\.");
        if (str.length > 0) {
            if (str[str.length - 1] == null)
                return false;
            if (str[str.length - 1].contains("pdf")) {
                return true;
            }
        }
        return false;
    }

    public boolean isMp4() {
        if (edu == null || StringUtils.isBlank(edu.getUrl()))
            return false;
        if ("视频".equals(edu.getFileType())) {
            return true;
        }
        return false;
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
