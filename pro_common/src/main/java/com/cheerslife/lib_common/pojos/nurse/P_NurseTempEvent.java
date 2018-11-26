package com.cheerslife.lib_common.pojos.nurse;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-体温项目事件关联表
 */
public class P_NurseTempEvent extends ComPojo {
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
