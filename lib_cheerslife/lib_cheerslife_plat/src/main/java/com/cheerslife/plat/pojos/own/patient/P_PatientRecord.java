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
public class P_PatientRecord implements RealmModel, Initialization, IJsonPojo, Serializable {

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
        if (RecordTime != null) {
            if (RecordTime.contains("T"))
                RecordTime.replace("T", " ");
        }
    }

    @JsonProperty
    private String SignsName;//
    @JsonProperty
    private String SignsValue;//
    @JsonProperty
    private String RecordTime;//
    @JsonProperty
    private String NurseName;//

    public String getSignsName() {
        return SignsName;
    }

    public String getSignsValue() {
        return SignsValue;
    }

    public String getRecordTime() {
        return RecordTime != null ? RecordTime : "";
    }

    public String getNurseName() {
        return NurseName;
    }
    @JsonProperty
    private boolean IsDeleted;
}
