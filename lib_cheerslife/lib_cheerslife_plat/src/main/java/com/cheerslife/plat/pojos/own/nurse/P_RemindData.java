package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/28
 * des:
 */
@RealmClass
public class P_RemindData implements RealmModel, Initialization, IJsonPojo, Serializable {
    @Override
    public void init(Context cx, Object... params) {

    }

    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @JsonProperty
    @PrimaryKey
    private String ExeID;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private String ItemID;

    @JsonProperty
    private String InHosID;

    @JsonProperty
    private short InHosTimes;

    @JsonProperty
    private Date TimeRecord;

    @JsonProperty
    private String PeriodID;

    @JsonProperty
    private String TimeRange;

    private boolean isInsertToObserver;//是否插入观察者

    public void setExeID(String exeID) {
        ExeID = exeID;
    }

    public void setOfficeID(String officeID) {
        OfficeID = officeID;
    }

    public void setItemID(String itemID) {
        ItemID = itemID;
    }

    public void setInHosID(String inHosID) {
        InHosID = inHosID;
    }

    public void setInHosTimes(short inHosTimes) {
        InHosTimes = inHosTimes;
    }

    public void setTimeRecord(Date timeRecord) {
        TimeRecord = timeRecord;
    }

    public void setPeriodID(String periodID) {
        PeriodID = periodID;
    }

    public void setTimeRange(String timeRange) {
        TimeRange = timeRange;
    }

    public boolean isNew() {
        return isNew;
    }

    public long getTime() {
        return time;
    }

    public String getExeID() {
        return ExeID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getInHosID() {
        return InHosID != null ? InHosID : "";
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
        return TimeRange != null ? TimeRange : " ";
    }

    private boolean isAddRemin;//是否已加入提醒

    public boolean isAddRemin() {
        return isAddRemin;
    }

    public void setAddRemin(boolean addRemin) {
        isAddRemin = addRemin;
    }

    @JsonProperty
    private String CreatedBy;//建人
    @JsonProperty
    private Date CreateTime = new Date();//创建时间

    public Date getCreateTime() {
        return CreateTime;
    }

    @JsonProperty
    private String ModifiedBy;//修改人
    @JsonProperty
    private Date ModifyTime;//修改时间2
    @JsonProperty
    private boolean IsDeleted;//是否删除

}
