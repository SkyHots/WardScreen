package com.cheerslife.plat.pojos.own.patient;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */@RealmClass
public class P_PatientEvent implements RealmModel, Initialization,IJsonPojo, Serializable {


    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RecordId).hashCode();
    }
    private String RecordId;//记录编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private String EscapeType;//转义类别
    private String EventId;//事件编号
    private String EventName;//事件名称
    private String EventContent;//事件内容
    private boolean IsStop;//是否停止
    private Date StartDateTime;//开始时间
    private Date RecordDateTime;//记录时间
    private Date PlanTime;//计划时间
    private Date OperatorDateTime;//操作时间
    private String DoctorAdviceNO;//主医嘱编号
    private String SubDoctorAdviceNO;//子医嘱编号
    private Date SubDateTime;//提交时间
    private String StopDoctorAdviceNO;//停止主医嘱号
    private String StopSubDoctorAdviceNO;//停止子医嘱号
    private String EventType;//事件类型
    private boolean IsChange;//处理标记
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
