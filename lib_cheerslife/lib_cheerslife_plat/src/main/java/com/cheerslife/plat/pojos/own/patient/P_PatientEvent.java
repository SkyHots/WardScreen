package com.cheerslife.plat.pojos.own.patient;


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
 * date:2018/11/26
 * des:
 */
@RealmClass
public class P_PatientEvent implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RecordId).hashCode();
    }

    @JsonProperty
    private String RecordId;//记录编号
    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院次数
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String EscapeType;//转义类别
    @JsonProperty
    private String EventId;//事件编号
    @JsonProperty
    private String EventName;//事件名称
    @JsonProperty
    private String EventContent;//事件内容
    @JsonProperty
    private boolean IsStop;//是否停止
    @JsonProperty
    private Date StartDateTime;//开始时间
    @JsonProperty
    private Date RecordDateTime;//记录时间
    @JsonProperty
    private Date PlanTime;//计划时间
    @JsonProperty
    private Date OperatorDateTime;//操作时间
    @JsonProperty
    private String DoctorAdviceNO;//主医嘱编号
    @JsonProperty
    private String SubDoctorAdviceNO;//子医嘱编号
    @JsonProperty
    private Date SubDateTime;//提交时间
    @JsonProperty
    private String StopDoctorAdviceNO;//停止主医嘱号
    @JsonProperty
    private String StopSubDoctorAdviceNO;//停止子医嘱号
    @JsonProperty
    private String EventType;//事件类型
    @JsonProperty
    private boolean IsChange;//处理标记
    @JsonProperty
    private String DoctorAdviceType;//医嘱类型

    public String getRecordId() {
        return RecordId;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getEscapeType() {
        return EscapeType;
    }

    public String getEventId() {
        return EventId;
    }

    public String getEventName() {
        return EventName;
    }

    public String getEventContent() {
        return EventContent;
    }

    public boolean isStop() {
        return IsStop;
    }

    public Date getStartDateTime() {
        return StartDateTime;
    }

    public Date getRecordDateTime() {
        return RecordDateTime;
    }

    public Date getPlanTime() {
        return PlanTime;
    }

    public Date getOperatorDateTime() {
        return OperatorDateTime;
    }

    public String getDoctorAdviceNO() {
        return DoctorAdviceNO;
    }

    public String getSubDoctorAdviceNO() {
        return SubDoctorAdviceNO;
    }

    public Date getSubDateTime() {
        return SubDateTime;
    }

    public String getStopDoctorAdviceNO() {
        return StopDoctorAdviceNO;
    }

    public String getStopSubDoctorAdviceNO() {
        return StopSubDoctorAdviceNO;
    }

    public String getEventType() {
        return EventType;
    }

    public boolean isChange() {
        return IsChange;
    }

    public String getDoctorAdviceType() {
        return DoctorAdviceType;
    }
}
