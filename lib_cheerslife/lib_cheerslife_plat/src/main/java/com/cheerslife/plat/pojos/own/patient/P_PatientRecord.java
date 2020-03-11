package com.cheerslife.plat.pojos.own.patient;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/12/17
 * des:患者护理记录单信息
 */

public class P_PatientRecord implements Serializable {

    private int UUID = hashCode();
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();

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
