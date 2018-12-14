package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/13
 * des:
 */
@RealmClass
public class P_NurseItemExeRecord implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ExeID).hashCode();
    }


    @JsonProperty
    private String ExeID;//执行编号

    @JsonProperty
    private String OfficeID;//科室编号

    @JsonProperty
    private String ItemID;//项目编号

    @JsonProperty
    private String InHosId;//住院号

    @JsonProperty
    private short InHosTimes;//住院次数

    @JsonProperty
    private Date TimeRecord;//记录时间

    @JsonProperty
    private String PeriodID;//频次


    @JsonProperty
    private String TimeRange;//时间范围

    @JsonProperty
    private Date OperateTime;//操作时间

    public String getExeID() {
        return ExeID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getInHosId() {
        return InHosId;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public Date getTimeRecord() {
        return TimeRecord;
    }

    public String getPeriodID() {
        return PeriodID;
    }

    public String getTimeRange() {
        return TimeRange;
    }

    public Date getOperateTime() {
        return OperateTime;
    }
}
