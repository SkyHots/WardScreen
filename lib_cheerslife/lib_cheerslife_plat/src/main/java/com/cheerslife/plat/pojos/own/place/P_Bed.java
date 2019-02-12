package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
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
 * des:
 */
@RealmClass
public class P_Bed implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + HISBedNo).hashCode();
        orderindex = (short) params[0];
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;

    private short orderindex;//服务端返回集合默认顺序

    public short getOrderindex() {
        return orderindex;
    }

    @JsonProperty
    private String OfficeID;//OfficeID
    @JsonProperty
    private String HISBedNo;//HIS床位编号
    @JsonProperty
    private String BedNo;//科床号
    @JsonProperty
    private short BedStatus;//床位状态
    @JsonProperty
    private String BedType;//床位类型
    @JsonProperty
    private boolean BedAdded;//是否加床
    @JsonProperty
    private String Commentary;//注释
    @JsonProperty
    private short Order;//床位排序

    public String getOfficeID() {
        return OfficeID;
    }

    public String getHISBedNo() {
        return HISBedNo != null ? HISBedNo : "";
    }

    public String getBedNo() {
        return BedNo != null ? BedNo : "";
    }

    public short getBedStatus() {
        return BedStatus;
    }

    public String getBedType() {
        return BedType;
    }

    public boolean isBedAdded() {
        return BedAdded;
    }

    public String getCommentary() {
        return Commentary;
    }

    public short getOrder() {
        return Order;
    }

    public P_Patient getPatient() {
        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", BedNo)
                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
        return patient;
    }

    public String getPatientLevelColor() {
        P_Patient patient = getPatient();
        if (patient == null)
            return "#ffcccccc";
        else
            return patient.getLevelColor();

    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
