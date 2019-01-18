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
 * date:2018/11/26
 * des:病人 费用信息表
 */
@RealmClass
public class P_PatientCost implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    public int getUUID() {
        return UUID;
    }

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        if (params != null) {
            OfficeID = (String) params[0];
        }
        UUID = String.valueOf(InHosID + InHosTimes + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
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
