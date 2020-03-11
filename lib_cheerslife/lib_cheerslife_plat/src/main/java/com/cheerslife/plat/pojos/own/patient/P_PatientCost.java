package com.cheerslife.plat.pojos.own.patient;


import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人 费用信息表
 */

public class P_PatientCost implements Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    public int getUUID() {
        return UUID;
    }

    private int UUID;

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院次数
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private float PrepaymentAmount;//预交款
    @JsonProperty
    private float TotalConsumeAmount;//总花费
    @JsonProperty
    private float BalanceAmount;//余额
    @JsonProperty
    private String MedicalInsuranceType;//医保类型
    @JsonProperty
    private String ContactPhone;//联系方式


    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public float getPrepaymentAmount() {
        return PrepaymentAmount;
    }

    public float getTotalConsumeAmount() {
        return TotalConsumeAmount;
    }

    public float getBalanceAmount() {
        return BalanceAmount;
    }

    public String getMedicalInsuranceType() {
        return MedicalInsuranceType != null ? MedicalInsuranceType : " ";
    }

    public String getContactPhone() {
        return ContactPhone;
    }


    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
