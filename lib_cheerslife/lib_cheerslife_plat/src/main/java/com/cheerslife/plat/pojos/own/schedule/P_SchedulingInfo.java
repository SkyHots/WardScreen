package com.cheerslife.plat.pojos.own.schedule;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/12/11
 * des:
 */

public class P_SchedulingInfo implements Serializable, Comparable {
    private int UUID;
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();

    @JsonProperty
    private String queryDate;
    @JsonProperty
    private String SchedulingInfoRecordID;//人员排班编号

    @JsonProperty
    private Date ToWorkDate;//上班日期

    @JsonProperty
    private String UserID;//人员编号

    @JsonProperty
    private String OfficeID;//科室编号

    @JsonProperty
    private String ScheTypeID;//班次编号

    @JsonProperty
    private String Type;//人员类型

    @JsonProperty
    private String OperatorID;//操作员编号

    @JsonProperty
    private Date ModifyDate;//修改时间


    public String getSchedulingInfoRecordID() {
        return SchedulingInfoRecordID;
    }

    public Date getToWorkDate() {
        return ToWorkDate;
    }

    public String getUserID() {
        return UserID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getScheTypeID() {
        return ScheTypeID;
    }

    public String getType() {
        return Type;
    }

    public String getOperatorID() {
        return OperatorID;
    }

    public Date getModifyDate() {
        return ModifyDate;
    }

    @Override
    public int compareTo(Object o) {
        return 1;
    }

    @JsonProperty
    private boolean IsDeleted;
}
