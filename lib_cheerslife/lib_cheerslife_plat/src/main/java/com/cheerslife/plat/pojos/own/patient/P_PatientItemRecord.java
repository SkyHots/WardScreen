package com.cheerslife.plat.pojos.own.patient;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/17
 * des:患者护理记录单信息
 */
@RealmClass
public class P_PatientItemRecord implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID = hashCode();
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private String InHosID;

    @JsonProperty
    private short InHosTimes;

    @JsonProperty
    private String SignsName;

    @JsonProperty
    private String RecordTime;

    @JsonProperty
    private String NurseName;

    @JsonProperty
    private String ValueDesc;

    @JsonProperty
    private String FormSource;

    @JsonProperty
    private String OperateDate;

    @JsonProperty
    private String SignsValue;

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getSignsName() {
        return SignsName;
    }

    public String getRecordTime() {
        return RecordTime;
    }

    public String getNurseName() {
        return NurseName;
    }

    public String getValueDesc() {
        return ValueDesc;
    }

    public String getFormSource() {
        return FormSource;
    }

    public String getOperateDate() {
        return OperateDate;
    }

    public String getSignsValue() {
        return SignsValue;
    }
}
