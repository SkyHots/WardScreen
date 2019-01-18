package com.cheerslife.plat.pojos.own.arrange;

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
 * date:2018/12/4
 * des:
 */
public class P_ThreePlanSchedule implements IJsonPojo, Serializable {
    @JsonProperty
    private Date AppDate;//班次时间
    @JsonProperty
    private String Scheduling;//班次
    @JsonProperty
    private String ScheColor;//班次颜色
    @JsonProperty
    private short OrderIndex;//排序
    @JsonProperty
    private String OfficeID;//科室编号
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long object = TimeUtils.getNowTime();
    @JsonProperty
    private boolean IsDeleted;
    public void init(){
        if (IsDeleted)
            isNew = false;
    }

    public Date getAppDate() {
        return AppDate;
    }

    public String getScheduling() {
        return Scheduling;
    }

    public String getScheColor() {
        return ScheColor;
    }

    public short getOrderIndex() {
        return OrderIndex;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public void setAppDate(Date appDate) {
        AppDate = appDate;
    }

    public void setScheduling(String scheduling) {
        Scheduling = scheduling;
    }

    public void setScheColor(String scheColor) {
        ScheColor = scheColor;
    }

    public void setOrderIndex(short orderIndex) {
        OrderIndex = orderIndex;
    }
}
