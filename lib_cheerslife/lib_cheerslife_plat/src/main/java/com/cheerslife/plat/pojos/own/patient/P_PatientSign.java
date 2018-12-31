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
 * des:病人-数值型体征记录明细表
 */
@RealmClass
public class P_PatientSign implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID + SignsName + SignsValue + RecordTime + NurseName + RecordTimeDesc + FormSource + OperateDate + Description + SignsValue1).hashCode();
    }

    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private String SignsName;//体征名称
    private short SignsValue;//体征值
    private Date RecordTime;//记录时间
    private String NurseName;//护士名称
    private String RecordTimeDesc;//时间描述
    private String FormSource;//来源
    private Date OperateDate;//操作时间
    private String Description;//描述
    private short SignsValue1;//体征值1

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getSignsName() {
        return SignsName;
    }

    public short getSignsValue() {
        return SignsValue;
    }

    public Date getRecordTime() {
        return RecordTime;
    }

    public String getNurseName() {
        return NurseName;
    }

    public String getRecordTimeDesc() {
        return RecordTimeDesc;
    }

    public String getFormSource() {
        return FormSource;
    }

    public Date getOperateDate() {
        return OperateDate;
    }

    public String getDescription() {
        return Description;
    }

    public short getSignsValue1() {
        return SignsValue1;
    }
}
