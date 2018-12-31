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
 * des:护士-护理项目定期提醒记录
 */
@RealmClass
public class P_NurseItemRemind implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ExeID).hashCode();
    }

    private String ExeID;//执行编号
    private String OfficeID;//科室编号
    private String ItemID;//项目编号
    private String InHosId;//住院号
    private short InHosTimes;//住院次数
    private Date TimeRecord;//记录时间
    private String PeriodID;//频次
    private String TimeRange;//时间范围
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
