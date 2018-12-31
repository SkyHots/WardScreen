package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.realm.RealmModel;
import io.realm.RealmResults;
import io.realm.annotations.LinkingObjects;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-体温项目设置表字表
 */
@RealmClass
public class P_NurseTempItemSub implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RuleID).hashCode();
        OfficeID = Plat.OFFICEID;
    }

    private String OfficeID;//

    @JsonProperty
    private String RuleID;//

    @JsonProperty
    private String FrequencyID;//

    @JsonProperty
    private float DownLimit;//

    @JsonProperty
    private float UpperLimit;//

    @JsonProperty
    private short MeasureTimesInPeriod;//

    @JsonProperty
    private short HypothermiaSustainedDays;//

    @JsonProperty
    private short HypothermiaSustainedTimes;//

    @JsonProperty
    private short Priority;//

    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院时间
    @JsonProperty
    private String EventStatus;//事件状态
    @JsonProperty
    private String ConditionID;//身份编号
    @JsonProperty
    private Date StartTime;//开始时间

    @LinkingObjects("nurseTempItemSubs")
    private final RealmResults<P_NurseTempItem> owners = null;

    public RealmResults<P_NurseTempItem> getOwners() {
        return owners;
    }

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

    public short getHypothermiaSustainedDays() {
        return HypothermiaSustainedDays;
    }

    public short getHypothermiaSustainedTimes() {
        return HypothermiaSustainedTimes;
    }

    public short getPriority() {
        return Priority;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getEventStatus() {
        return EventStatus;
    }

    public String getConditionID() {
        return ConditionID;
    }

    public Date getStartTime() {
        return StartTime;
    }
}
