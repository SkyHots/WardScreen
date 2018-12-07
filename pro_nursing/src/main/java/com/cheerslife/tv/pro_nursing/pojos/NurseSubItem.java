package com.cheerslife.tv.pro_nursing.pojos;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class NurseSubItem extends NurseItem123 {

    @JsonProperty
    public String PeriodName;

    @JsonProperty
    public String PerfromTimes;

    @JsonProperty
    public String PeriodID;

    @JsonProperty
    public String PeriodType;

    @JsonProperty
    public String ShowContent;

    @JsonProperty
    public Integer Order;

    @JsonProperty
    public String ItemSQL;

    @JsonProperty
    public Integer MaxLine;

    @JsonProperty
    public String TitleSize;

    @JsonProperty
    public String BedNoSize;

    @JsonProperty
    public String BedNoColor;

    @JsonProperty
    public boolean IsShowLeaveHospital;

    @JsonProperty
    public boolean IsOrderbyStartTime;

    @JsonProperty
    public boolean IsOrderbySign;


    @Override
    public String getID() {
        return PeriodID;
    }

    public String getParentID() {
        return super.getID();
    }

    @Override
    public String getName() {
        return PeriodName;
    }

    public String getParentName() {
        return super.getName();
    }

}
