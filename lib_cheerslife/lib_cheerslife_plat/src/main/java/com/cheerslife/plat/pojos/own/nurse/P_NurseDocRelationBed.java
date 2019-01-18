package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/12
 * des:护士管床
 */
@RealmClass
public class P_NurseDocRelationBed implements RealmModel, Initialization, IJsonPojo, Serializable {

    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @JsonProperty
    private String UserID;
    @JsonProperty
    private String OfficeID;

    public String getOfficeID() {
        return OfficeID;
    }

    @JsonProperty
    private String HISBedNo;

    public String getUserID() {
        return UserID != null ? UserID : "";
    }

    public String getHISBedNo() {
        return HISBedNo;
    }

    @PrimaryKey
    private int UUID = hashCode();

    @Override
    public void init(Context cx, Object... params) {
        OfficeID = Plat.OFFICEID;
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;

}
