package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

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
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID + InHosTimes + ConditionID).hashCode();
        OfficeID = Plat.OFFICEID;
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;//
    @JsonProperty
    private String InHosID;//

    @JsonProperty
    private short InHosTimes;//

    private String OfficeID;//

    @JsonProperty
    private String EventStatus;//

    @JsonProperty
    private String ConditionID;//

    @JsonProperty
    private Date StartTime;


    public String getInHosID() {
        return InHosID;
    }

    public void setInHosID(String inHosID) {
        InHosID = inHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public void setInHosTimes(short inHosTimes) {
        InHosTimes = inHosTimes;
    }

    public String getEventStatus() {
        return EventStatus;
    }

    public void setEventStatus(String eventStatus) {
        EventStatus = eventStatus;
    }

    public String getConditionID() {
        return ConditionID;
    }

    public void setConditionID(String conditionID) {
        ConditionID = conditionID;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public void setStartTime(Date startTime) {
        StartTime = startTime;
    }
}
