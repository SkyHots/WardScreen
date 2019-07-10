package com.cheerslife.plat.pojos.own.patient;


import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;

import com.cheerslife.RootPlat;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
@RealmClass
public class P_PatientEvent implements IRealmData, Serializable {
    @PrimaryKey
    private int UUID;
    private String OFFWARD;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RecordId).hashCode();
        patientUUID = String.valueOf(InHosID + InHosTimes + OfficeID).hashCode();
        initEventIconAndText((List<P_PatientEvent>) params[0]);
        order = (int) params[1];
        if (!IsDeleted) {
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
        }

    }

    @JsonProperty
    private boolean IsDeleted;

    private int order;
    private int patientUUID;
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
    private int IsStop;//是否停止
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


    public int getPatientUUID() {
        return patientUUID;
    }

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

    public int isStop() {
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

    private String icon = "-1";//图标
    private String content;//事件类型  不同类型事件 最好不同值
    private String grade;//评分

    public String getIcon() {
        return icon != null ? icon : null;
    }

    public String getContent() {
        return content != null ? content : " ";
    }

    public String getGrade() {
        return grade;
    }

    @TargetApi(Build.VERSION_CODES.N)
    private void initEventIconAndText(List<P_PatientEvent> list) {
        if (IsStop == 0) {
            if ("入科".equals(EventName)) {
                if (PlanTime != null && !TimeUtils.isToday(PlanTime.getTime())) {
                    return;
                }
                icon = "\ue93a";
                content = "今日入院";
            } else if ("转入".equals(EventName)) {
                if (PlanTime != null && !TimeUtils.isToday(PlanTime.getTime())) {
                    return;
                }
                icon = "\ue937";
                content = "今日入院";
            } else if ("出院".equals(EventName)) {
                if (PlanTime != null && !TimeUtils.isToday(PlanTime.getTime())) {
                    return;
                }
                icon = "\ue939";
                content = "今日出院";
            } else if ("转出".equals(EventName)) {
                if (PlanTime != null && !TimeUtils.isToday(PlanTime.getTime())) {
                    return;
                }
                icon = "\ue938";
                content = "今日出院";
            } else if ("手术".equals(EventName)) {
                if (PlanTime != null && !TimeUtils.isToday(PlanTime.getTime())) {
                    return;
                }
                icon = "\ue936";
                content = "今日手术";
            } else if ("过敏".equals(EventName)) {
                icon = "\ue966";
                content = "过敏";
            } else if ("饮食".equals(EventName) && EventContent != null && EventContent.contains("禁饮食")) {
                icon = "\ue95d";
                content = "禁饮食";
            } else if ("导管高危".equals(EventName)) {
                icon = "\ue906";
                List<P_PatientEvent> events = list.stream().filter(p -> p.InHosID.equals(InHosID) && p.InHosTimes == InHosTimes && Plat.OFFICEID.equals(p.OfficeID)
                        && "导管评分".equals(p.EventName)).collect(Collectors.toList());
                if (events != null && events.size() > 0) {
                    grade = events.get(0).EventContent;
                }
                content = "导管高危" + grade;
            } else if ("压疮高危".equals(EventName)) {
                icon = "\ue903";
                List<P_PatientEvent> events = list.stream().filter(p -> p.InHosID.equals(InHosID) && p.InHosTimes == InHosTimes && Plat.OFFICEID.equals(p.OfficeID)
                        && "压疮评分".equals(p.EventName)).collect(Collectors.toList());
                if (events != null && events.size() > 0) {
                    grade = events.get(0).EventContent;
                }
                content = "压疮高危" + grade;
            } else if ("跌倒坠床".equals(EventName)) {
                icon = "\ue927";
                List<P_PatientEvent> events = list.stream().filter(p -> p.InHosID.equals(InHosID) && p.InHosTimes == InHosTimes && Plat.OFFICEID.equals(p.OfficeID)
                        && "跌倒坠床评分".equals(p.EventName)).collect(Collectors.toList());
                if (events != null && events.size() > 0) {
                    grade = events.get(0).EventContent;
                }
                content = "跌倒坠床" + grade;
            } else if ("情绪评分".equals(EventName)) {
                int value = 0;
                icon = "\ue90b";
                try {
                    value = Integer.parseInt(EventContent);
                    grade = String.valueOf(value);
                } catch (Exception e) {
                }
                if (value < 2) {
                    icon = "\ue935";
                    content = "情绪-无痛";
                } else if (value < 4) {
                    icon = "\ue9bb";
                    content = "情绪-轻微疼痛";
                } else if (value < 6) {
                    icon = "\ue9bc";
                    content = "情绪-轻度疼痛";
                } else if (value < 8) {
                    icon = "\ue9be";
                    content = "情绪-中度疼痛";
                } else if (value < 10) {
                    icon = "\ue9bf";
                    content = "情绪-重度疼痛";
                } else {
                    icon = "\ue9bd";
                    content = "情绪-剧痛";
                }
            }
        }

    }

    @Override
    public int getUUID() {
        return 0;
    }

    @Override
    public RealmList getRealmList() {
        return null;
    }

    @Override
    public List getSubItems() {
        return null;
    }
}
