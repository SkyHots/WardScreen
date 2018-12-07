package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public class P_NurseTempItemCondition implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RuleID + FrequencyID).hashCode();
    }

    @JsonProperty
    private String RuleID;//条件编号
    @JsonProperty
    private String FrequencyID;//周期编号
    @JsonProperty
    private float DownLimit;//下线
    @JsonProperty
    private float UpperLimit;//上线
    @JsonProperty
    private short MeasureTimesInPeriod;//周期测量次数
    @JsonProperty
    private short SustainedDays;//持续天数
    @JsonProperty
    private short DownDays;//下降天数


    public String getRuleID() {
        return RuleID;
    }

    public String getFrequencyID() {
        return FrequencyID;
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
