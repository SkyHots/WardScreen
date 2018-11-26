package com.cheerslife.lib_common.pojos.nurse;

import com.cheerslife.lib_common.pojos.ComPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-记录项目记录表
 */
public class P_NurseItemRecord extends ComPojo {
    private String DetailID;//明细编号
    private String OfficeID;//科室编号
    private String PeriodID;//频率编号
    private String ItemContent;//项目内容
    private short PerfromTimes;//执行次数
    private short PerformedTimes;//已执行次数
    private Date CollectDate;//记录时间
    private String ItemID;//项目编号
    private String ItemType;//项目类别
    private String InHosId;//住院号
    private short InHosTimes;//住院次数
    private String CheckState;//状态
    private Date StartTime;//医嘱开始时间

    public String getDetailID() {
        return DetailID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getPeriodID() {
        return PeriodID;
    }

    public String getItemContent() {
        return ItemContent;
    }

    public short getPerfromTimes() {
        return PerfromTimes;
    }

    public short getPerformedTimes() {
        return PerformedTimes;
    }

    public Date getCollectDate() {
        return CollectDate;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getItemType() {
        return ItemType;
    }

    public String getInHosId() {
        return InHosId;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getCheckState() {
        return CheckState;
    }

    public Date getStartTime() {
        return StartTime;
    }
}
