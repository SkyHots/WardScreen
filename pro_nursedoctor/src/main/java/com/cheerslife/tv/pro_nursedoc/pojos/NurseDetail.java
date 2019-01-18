package com.cheerslife.tv.pro_nursedoc.pojos;

import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2018/12/2
 * des:
 */
public class NurseDetail {
    public P_Nurse nurse;
    public String officeName;

    public String getBirthday() {
        if (nurse == null || nurse.getBirthday() == null)
            return " ";
        return nurse.isIslunar() ? "农历"+ TimeUtils.SDF_DATE.format(nurse.getBirthday())
                : "公历" + TimeUtils.SDF_DATE.format(nurse.getBirthday());
    }

    public String getVocationalTime() {
        if (nurse == null || nurse.getVocationalTime() == null)
            return " ";
        return TimeUtils.SDF_DATE.format(nurse.getVocationalTime());
    }
}
