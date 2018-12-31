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
import io.realm.annotations.Required;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人-转床记录表
 */
@RealmClass
public class P_PatientChangeBed implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(TranID + OfficeID).hashCode();
    }

    private String TranID;//换床编号
    private String OfficeID;//现科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OldBedID;//转出床号
    private String NewBedID;//转入床号
    private Date TranDate;//换床时间
    private short TranStatus;//换床状态
    private String Commentary;//备注
    private String PatientName;//患者姓名
    private String OldOfficeID;//旧科室编号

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

    public String getOldOfficeID() {
        return OldOfficeID;
    }
}
