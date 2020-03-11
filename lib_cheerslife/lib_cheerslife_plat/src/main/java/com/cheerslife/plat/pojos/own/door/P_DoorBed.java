package com.cheerslife.plat.pojos.own.door;

import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
public class P_DoorBed implements Serializable {

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String BedNO;
    @JsonProperty
    private String HisBedNO;
    @JsonProperty
    private String WardID;
    @JsonProperty
    private String WardCardUrl;
    @JsonProperty
    private P_DoorNurse Nurse;
    public P_DoorNurse getNurse() {
        return Nurse;
    }

    @JsonProperty
    private P_DoorDoctor Doctor;

    public P_DoorDoctor getDoctor() {
        return Doctor;
    }

    @JsonProperty
    private P_PatientInfo PatientInfo;

    @JsonProperty
    private String PatientMatters;

    public P_PatientInfo getPatientInfo() {
        return PatientInfo;
    }

    public String getBedNO() {
        return BedNO;
    }

    public String getHisBedNO() {
        return HisBedNO;
    }

    public String getWardID() {
        return WardID;
    }

    public String getWardCardUrl() {
        return WardCardUrl;
    }

    /**
     * 获取护理颜色
     */
    public String getLevelColor() {
        if (PatientInfo != null) {
            String level;
            switch (PatientInfo.getNurseLevel()) {
                case 1:
                    level = "Ⅰ级护理";
                    break;
                case 2:
                    level = "Ⅱ级护理";
                    break;
                case 3:
                    level = "Ⅲ级护理";
                    break;
                case 4:
                    level = "特级护理";
                    break;
                default:
                    return null;
            }
            List<P_ColorConfig> list = MMKVUtils.readP_ColorConfigList();
            for (P_ColorConfig config:list) {
                if (config!=null&&level.equals(config.getLevel())){
                    return config.getFirstColor();
                }
            }
        }
        return null;
    }

    public static boolean isValid(P_DoorBed doorBed) {
        if (doorBed == null || doorBed.getPatientInfo() == null || !Plat.BEDNO.equals(doorBed.getBedNO()))
            return false;
        else
            return true;
    }
}
