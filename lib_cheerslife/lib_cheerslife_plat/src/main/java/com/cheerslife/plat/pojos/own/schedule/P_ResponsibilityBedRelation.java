package com.cheerslife.plat.pojos.own.schedule;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.RealmResults;
import io.realm.annotations.LinkingObjects;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/11
 * des:
 */
@RealmClass
public class P_ResponsibilityBedRelation implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ResponsibilityID + OfficeID + HisBedNo).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String ResponsibilityID;//责任编号

    @JsonProperty
    private String OfficeID;//科室编号

    @JsonProperty
    private String HisBedNo;//床位号

    @LinkingObjects("BedRelationList")
    private final RealmResults<P_ResponsibilityGroup> group = null;


    public String getResponsibilityID() {
        return ResponsibilityID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getHISBedNo() {
        return HisBedNo;
    }
}
