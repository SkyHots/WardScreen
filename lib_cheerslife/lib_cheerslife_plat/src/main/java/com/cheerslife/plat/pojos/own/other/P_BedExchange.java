package com.cheerslife.plat.pojos.own.other;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/8
 * des:
 */
@RealmClass
public class P_BedExchange implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID = hashCode();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted || !Plat.OFFICEID.equals(OfficeID))
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String TranID;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private String InHosID;

    @JsonProperty
    private short InHosTimes;

    @JsonProperty
    private String OldBedID;

    @JsonProperty
    private String NewBedID;

    @JsonProperty
    private Date TranDate;

    @JsonProperty
    private short TranStatus;

    @JsonProperty
    private String Commentary;

    @JsonProperty
    private String PatientName;

    @JsonProperty
    private String ToOfficeID;

    @JsonProperty
    private String FormOfficeID;


    public String getTranID() {
        return TranID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOldBedID() {
        return OldBedID;
    }

    public String getNewBedID() {
        return NewBedID;
    }

    public Date getTranDate() {
        return TranDate;
    }

    public short getTranStatus() {
        return TranStatus;
    }

    public String getCommentary() {
        return Commentary;
    }

    public String getPatientName() {
        return PatientName;
    }

    public String getToOfficeID() {
        return ToOfficeID;
    }

    public String getFormOfficeID() {
        return FormOfficeID;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
