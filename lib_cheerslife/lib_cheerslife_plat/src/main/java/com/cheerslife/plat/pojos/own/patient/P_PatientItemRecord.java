package com.cheerslife.plat.pojos.own.patient;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/12/17
 * des:患者护理记录单信息
 */

public class P_PatientItemRecord implements Serializable {

    private int UUID = hashCode();
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();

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
