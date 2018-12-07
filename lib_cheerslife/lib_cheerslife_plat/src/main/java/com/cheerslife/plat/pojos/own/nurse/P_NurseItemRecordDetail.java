package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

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
public class P_NurseItemRecordDetail implements RealmModel,Initialization, IJsonPojo, Serializable {


    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(RecordDetailID).hashCode();
    }
    private String RecordDetailID;//明细编号
    private String OfficeID;//科室编号
    private String DetailId;//记录编号
    private String DetailContent;//医嘱内容
    private String ExcuteTime;//执行时间
    private short OrderIndex;//序号
    private boolean IsEdited;//是否可编辑
    private String DoctorAdviceNo;//主医嘱号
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
        return DetailContent;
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
