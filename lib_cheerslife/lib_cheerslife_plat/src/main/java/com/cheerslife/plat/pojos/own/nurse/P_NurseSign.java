package com.cheerslife.plat.pojos.own.nurse;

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
 * des:护士—-体征记录表
 */
@RealmClass
public class P_NurseSign implements RealmModel, Initialization,IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID+InHosTimes).hashCode();
    }
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String ConditionID;//体温周期编号
    private String OfficeID;//科室编号
    private float SignsValue;//体征值
    private String SignsName;//体征名称
    private String NurseName;//护士姓名
    private Date StartTime;//开始时间
    private short SignsIndex;//测量次数
    private short ChangeIndex;//下降次数
    private String DataSource;//数据来源
    private boolean IsExpired;//是否失效
    private short PlanDayCount;//计划持续天数

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getConditionID() {
        return ConditionID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public float getSignsValue() {
        return SignsValue;
    }

    public String getSignsName() {
        return SignsName;
    }

    public String getNurseName() {
        return NurseName;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public short getSignsIndex() {
        return SignsIndex;
    }

    public short getChangeIndex() {
        return ChangeIndex;
    }

    public String getDataSource() {
        return DataSource;
    }

    public boolean isExpired() {
        return IsExpired;
    }

    public short getPlanDayCount() {
        return PlanDayCount;
    }
}
