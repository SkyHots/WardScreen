package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.RealmResults;
import io.realm.annotations.LinkingObjects;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
@RealmClass
public class P_PatientInfo implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    public boolean isNew() {
        return isNew;
    }

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(Plat.OFFICEID + Plat.WARDID + InHosID + InHosTimes).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String InHosID;
    @JsonProperty
    private int InHosTimes;
    @JsonProperty
    private String PatientName;
    @JsonProperty
    private String Gender;
    @JsonProperty
    private String Birthday;
    @JsonProperty
    private String Nation;
    @JsonProperty
    private int NurseLevel;
    @JsonProperty
    private String Diagnosis;
    @JsonProperty
    private String InHosDate;
    @JsonProperty
    private int PatientCondition;
    @JsonProperty
    private String PatientFileNO;
    @JsonProperty
    private String OutHosDate;
    @JsonProperty
    private String InHosState;
    @JsonProperty
    private String Age;
    @JsonProperty
    private String HisBedNo;
    @JsonProperty
    private String WardID;
    @JsonProperty
    private String ContactPhone;
    @JsonProperty
    private int BedState;

    public String getInHosID() {
        return InHosID;
    }

    public int getInHosTimes() {
        return InHosTimes;
    }

    public String getPatientName() {
        return PatientName;
    }

    public String getGender() {
        return Gender;
    }

    public String getBirthday() {
        return Birthday;
    }

    public String getNation() {
        return Nation;
    }

    public int getNurseLevel() {
        return NurseLevel;
    }

    public String getDiagnosis() {
        return Diagnosis;
    }

    public String getInHosDate() {
        return InHosDate;
    }

    public int getPatientCondition() {
        return PatientCondition;
    }

    public String getPatientFileNO() {
        return PatientFileNO;
    }

    public String getOutHosDate() {
        return OutHosDate;
    }

    public Object getInHosState() {
        return InHosState;
    }

    public String getAge() {
        return Age;
    }

    public String getHisBedNo() {
        return HisBedNo;
    }

    public String getWardID() {
        return WardID;
    }

    public String getContactPhone() {
        return ContactPhone;
    }

    public int getBedState() {
        return BedState;
    }
}
