package com.cheerslife.plat.pojos.own.patient;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人-状态信息表
 */@RealmClass
public class P_PatientStatus implements RealmModel, Initialization,IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + InHosID +InHosTimes).hashCode();
    }
    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String LSP_OfficeID;//病人-_科室编号
    private String Status;//状态
    private Date StartTime;//开始时间
    private Date EndTime;//失效时间

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getLSP_OfficeID() {
        return LSP_OfficeID;
    }

    public String getStatus() {
        return Status;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public Date getEndTime() {
        return EndTime;
    }
}
