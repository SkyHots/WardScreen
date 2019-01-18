package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-护理项目明细表
 */
@RealmClass
public class P_NurseItemRecordDetail implements RealmModel, Initialization, IJsonPojo, Serializable {


    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RecordDetailID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String RecordDetailID;//明细编号
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String DetailId;//记录编号
    @JsonProperty
    private String DetailContent;//医嘱内容
    @JsonProperty
    private String ExcuteTime;//执行时间
    @JsonProperty
    private short OrderIndex;//序号
    @JsonProperty
    private boolean IsEdited;//是否可编辑
    @JsonProperty
    private String DoctorAdviceNo;//主医嘱号
    @JsonProperty
    private String SubDoctorAdviceNo;//字医嘱号

    public String getRecordDetailID() {
        return RecordDetailID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getDetailId() {
        return DetailId;
    }

    public String getDetailContent() {
        return DetailContent != null ? DetailContent : "";
    }

    public String getExcuteTime() {
        return ExcuteTime;
    }

    public short getOrderIndex() {
        return OrderIndex;
    }

    public boolean isEdited() {
        return IsEdited;
    }

    public String getDoctorAdviceNo() {
        return DoctorAdviceNo;
    }

    public String getSubDoctorAdviceNo() {
        return SubDoctorAdviceNo;
    }
}
