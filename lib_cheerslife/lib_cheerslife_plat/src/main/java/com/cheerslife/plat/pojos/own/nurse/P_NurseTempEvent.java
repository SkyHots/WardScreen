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
 * des:护士-体温项目事件关联表
 */
@RealmClass

public class P_NurseTempEvent implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(EventID + ConditionID + OfficeID).hashCode();
    }

    private String EventID;//事件编号
    private String ConditionID;//周期编号
    private String OfficeID;//科室编号
    private short DayCount;//持续天数
    private short Priority;//优先级
    private short MeasureTimes;//测量次数

    public String getEventID() {
        return EventID;
    }

    public String getConditionID() {
        return ConditionID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public short getDayCount() {
        return DayCount;
    }

    public short getPriority() {
        return Priority;
    }

    public short getMeasureTimes() {
        return MeasureTimes;
    }
}
