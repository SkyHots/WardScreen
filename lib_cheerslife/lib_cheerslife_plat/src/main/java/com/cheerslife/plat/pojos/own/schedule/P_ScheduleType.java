package com.cheerslife.plat.pojos.own.schedule;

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
 * date:2018/12/11
 * des:
 */
@RealmClass
public class P_ScheduleType implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    public int getUUID() {
        return UUID;
    }
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ScheTypeID + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String ScheTypeID;//班次编号

    @JsonProperty
    private String OfficeID;//科室编号

    @JsonProperty
    private String ResponsibilityID;//责任编号

    @JsonProperty
    private String ScheName;//班次名称

    @JsonProperty
    private String TypeName;//班次分类

    @JsonProperty
    private Date StartTime;//开始时间

    @JsonProperty
    private Date EndTime;//结束时间

    @JsonProperty
    private Date StartTime1;//开始时间1

    @JsonProperty
    private Date EndTime1;//结束时间1

    @JsonProperty
    private String WorkContentType;//管床类型

    @JsonProperty
    private float WorkHours;//工作时长

    @JsonProperty
    private int OrderIndex;//编号

    @JsonProperty
    private String OperatorID;//操作员编号

    @JsonProperty
    private Date ModifyTime;//修改时间

    @JsonProperty
    private String ScheColor;//班次颜色

    @JsonProperty
    private boolean IsHaving;//是否存在

    @JsonProperty
    private String TypeGroup;//分组类型

    @JsonProperty
    private String ScheduleType;//APN班次类型


    public String getScheTypeID() {
        return ScheTypeID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getResponsibilityID() {
        return ResponsibilityID;
    }

    public String getScheName() {
        return ScheName;
    }

    public String getTypeName() {
        return TypeName;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public Date getEndTime() {
        return EndTime;
    }

    public Date getStartTime1() {
        return StartTime1;
    }

    public Date getEndTime1() {
        return EndTime1;
    }

    public String getWorkContentType() {
        return WorkContentType;
    }

    public float getWorkHours() {
        return WorkHours;
    }

    public int getOrderIndex() {
        return OrderIndex;
    }

    public String getOperatorID() {
        return OperatorID;
    }

    public Date getModifyTime() {
        return ModifyTime;
    }

    public String getScheColor() {
        return ScheColor;
    }

    public boolean isHaving() {
        return IsHaving;
    }

    public String getTypeGroup() {
        return TypeGroup;
    }

    public String getScheduleType() {
        return ScheduleType;
    }
}
