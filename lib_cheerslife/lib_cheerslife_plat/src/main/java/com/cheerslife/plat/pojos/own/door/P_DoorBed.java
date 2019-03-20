package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
@RealmClass
public class P_DoorBed implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(Plat.OFFICEID + Plat.WARDID + BedNO).hashCode();
        if (Nurse != null)
            Nurse.init(null);
        if (Doctor != null)
            Doctor.init(null);
        if (PatientInfo != null)
            PatientInfo.init(null);
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;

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

    public boolean isNew() {
        return isNew;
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


}
