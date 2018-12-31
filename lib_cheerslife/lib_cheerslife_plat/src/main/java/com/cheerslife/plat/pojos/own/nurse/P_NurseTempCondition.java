package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-体温条件规则表
 */
@RealmClass
public class P_NurseTempCondition implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RuleID + ConditionID).hashCode();
    }

    private String RuleID;//条件编号
    private String ConditionID;//周期编号
    private float DownLimit;//下线
    private float UpperLimit;//上线
    private short MeasureTimesInPeriod;//周期测量次数
    private short SustainedDays;//持续天数
    private short DownDays;//下降天数

    public String getRuleID() {
        return RuleID;
    }

    public String getConditionID() {
        return ConditionID;
    }

    public float getDownLimit() {
        return DownLimit;
    }

    public float getUpperLimit() {
        return UpperLimit;
    }

    public short getMeasureTimesInPeriod() {
        return MeasureTimesInPeriod;
    }

    public short getSustainedDays() {
        return SustainedDays;
    }

    public short getDownDays() {
        return DownDays;
    }
}
