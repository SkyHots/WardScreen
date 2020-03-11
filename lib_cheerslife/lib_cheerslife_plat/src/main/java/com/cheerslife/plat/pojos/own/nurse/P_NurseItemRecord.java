package com.cheerslife.plat.pojos.own.nurse;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-记录项目记录表
 */

public class P_NurseItemRecord implements Serializable {

    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String DetailID;//明细编号
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String PeriodID;//频率编号
    @JsonProperty
    private String ItemContent;//项目内容
    @JsonProperty
    private short PerfromTimes;//执行次数
    @JsonProperty
    private short PerformedTimes;//已执行次数
    @JsonProperty
    private Date CollectDate;//记录时间
    @JsonProperty
    private String BedID;//消息提示  现住 次数
    @JsonProperty
    private String ItemID;//项目编号
    @JsonProperty
    private String ItemType;//项目类别
    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院次数
    @JsonProperty
    private String CheckState;//状态
    @JsonProperty
    private Date StartTime;//医嘱开始时间

    public String getDetailID() {
        return DetailID;
    }

    public String getOfficeID() {
        return OfficeID != null ? OfficeID : " ";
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
        return InHosID != null ? InHosID : " ";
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

    public String getBedID() {
        return BedID;
    }
}
