package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.StringUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-体温项目设置表字表
 */
public class P_NurseTempItemSub implements Initialization, IJsonPojo, Serializable {

    @Override
    public void init(Context cx, Object... params) {
    }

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
