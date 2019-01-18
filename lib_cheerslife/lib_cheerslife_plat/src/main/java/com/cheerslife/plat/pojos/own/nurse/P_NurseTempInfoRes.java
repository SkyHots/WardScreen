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
 * date:2019/1/15
 * des:
 */
@RealmClass
public class P_NurseTempInfoRes implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();


    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID + InHosTimes + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院次数
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String SignsValue;//体征值
    @JsonProperty
    private String RecordTime;//记录时间

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getSignsValue() {
        return SignsValue;
    }

    public String getRecordTime() {
        return RecordTime;
    }

    @JsonProperty
    private String SignsName;//体征名


    @JsonProperty
    private String NurseName;//护士名
    @JsonProperty
    private String ValueDesc;//描述信息
    @JsonProperty
    private String FormSource;//来源
    @JsonProperty
    private String OperateDate;//
    @JsonProperty
    private boolean IsDeleted;


}
