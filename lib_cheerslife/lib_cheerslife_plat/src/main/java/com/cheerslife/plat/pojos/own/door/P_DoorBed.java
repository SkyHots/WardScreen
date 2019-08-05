package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
@RealmClass
public class P_DoorBed implements IRealmData, Serializable, Cloneable {
    @PrimaryKey
    private int UUID;
    private String OFFWARD;
    long time = System.currentTimeMillis();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(Plat.OFFICEID + Plat.WARDID + BedNO).hashCode();
        OfficeID = Plat.OFFICEID;
        if (Nurse != null)
            Nurse.init(null, BedNO);
        if (Doctor != null)
            Doctor.init(null, BedNO);
        if (PatientInfo != null)
            PatientInfo.init(null, BedNO);
        if (!IsDeleted)
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
    }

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
//    @Ignore
    private P_DoorNurse Nurse;

    public P_DoorNurse getNurse() {
        return Nurse;
    }

//    private RealmList<P_DoorNurse> realmnurses;
//
//    public RealmList<P_DoorNurse> getReamNurses() {
//        return realmnurses;
//    }

    @JsonProperty
//    @Ignore
    private P_DoorDoctor Doctor;

    public P_DoorDoctor getDoctor() {
        return Doctor;
    }

//    private RealmList<P_DoorDoctor> realmDoctors;
//
//    public RealmList<P_DoorDoctor> getRealmDoctors() {
//        return realmDoctors;
//    }

    @JsonProperty
//    @Ignore
    private P_PatientInfo PatientInfo;

    public P_PatientInfo getPatientInfo() {
        return PatientInfo;
    }

//    private RealmList<P_PatientInfo> realmPatientInfos;
//
//    public RealmList<P_PatientInfo> getRealmPatientInfos() {
//        return realmPatientInfos;
//    }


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
            P_ColorConfig colorConfig = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level", level)
                    .equalTo("isNew", true).findFirst();
            if (colorConfig != null)
                return colorConfig.getFirstColor();
        }
        return null;
    }

    @Override
    public int getUUID() {
        return UUID;
    }

    @Override
    public RealmList getRealmList() {
        return null;
    }

    @Override
    public List getSubItems() {
        return null;
    }


    public static boolean isValid(P_DoorBed doorBed) {
        if (doorBed == null || doorBed.getPatientInfo() == null || !Plat.BEDNO.equals(doorBed.getBedNO()))
            return false;
        else
            return true;
    }
}
