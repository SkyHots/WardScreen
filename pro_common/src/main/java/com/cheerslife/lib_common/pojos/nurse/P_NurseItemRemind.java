package com.cheerslife.lib_common.pojos.nurse;

import com.cheerslife.lib_common.pojos.ComPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-护理项目定期提醒记录
 */
public class P_NurseItemRemind extends ComPojo {
    private String ExeID;//
    private String OfficeID;//
    private String ItemID;//
    private String InHosId;//
    private short InHosTimes;//
    private Date TimeRecord;//
    private String PeriodID;//
    private String TimeRange;//
    private Date OperateTime;//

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
