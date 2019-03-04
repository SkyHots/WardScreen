package com.cheerslife.plat.pojos.own.other;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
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
 * date:2018/12/8
 * des:
 */
@RealmClass
public class P_DoctorDuty implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID = hashCode();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String GroupID;

    @JsonProperty
    private String StaffID;

    @JsonProperty
    private String Name;

    @JsonProperty
    private Date ToWorkDate;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private String Classify;

    @JsonProperty
    private String WorkPhoto;

    @JsonProperty
    private String Phone;

    @JsonProperty
    private short Order;

    @JsonProperty
    private String GroupName;

    public String getGroupID() {
        return GroupID;
    }

    public String getStaffID() {
        return StaffID;
    }

    public String getName() {
        return Name != null ? Name : " 名称暂无";
    }

    public Date getToWorkDate() {
        return ToWorkDate;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getClassify() {
        return Classify;
    }

    public String getWorkPhoto() {
        return WorkPhoto == null ? null : (String.format("http://%s:%s/" + Plat.RES_DEFAULT_PATH, Plat.DEFAULT_HOST, Plat.RES_DEFAULT_PORT) + WorkPhoto);
    }

    public String getPhone() {
        return Phone != null ? Phone : " 电话暂无";
    }

    public short getOrder() {
        return Order;
    }

    public String getGroupName() {
        return GroupName;
    }
}
