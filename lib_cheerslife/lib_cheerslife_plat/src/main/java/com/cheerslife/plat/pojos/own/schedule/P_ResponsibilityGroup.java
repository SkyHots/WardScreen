package com.cheerslife.plat.pojos.own.schedule;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/11
 * des:
 */
@RealmClass
public class P_ResponsibilityGroup implements RealmModel, Initialization, IJsonPojo, Serializable, Comparable<P_ResponsibilityGroup> {
    public int getUUID() {
        return UUID;
    }
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ResponsibilityID).hashCode();
        if (ResponsibilityBedRelationList != null) {
            for (P_ResponsibilityBedRelation bedRelation : ResponsibilityBedRelationList) {
                bedRelation.init(null);
            }
        }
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
    private String GroupName;//责任分组名称

    @JsonProperty
    private String BedNoDesc;//床位描述

    @JsonProperty
    private short OrderIndex;//顺序编号

    @JsonProperty
    private String OperatorID;//操作员管理

    @JsonProperty
    private Date ModifyTime;//修改时间

    @JsonProperty
    @Ignore
    private List<P_ResponsibilityBedRelation> ResponsibilityBedRelationList;

    public List<P_ResponsibilityBedRelation> getResponsibilityBedRelationList() {
        return ResponsibilityBedRelationList;
    }


    private RealmList<P_ResponsibilityBedRelation> BedRelationList;

    public RealmList<P_ResponsibilityBedRelation> getBedRelationList() {
        return BedRelationList;
    }

    public String getResponsibilityID() {
        return ResponsibilityID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getGroupName() {
        return GroupName;
    }

    public String getBedNoDesc() {
        return BedNoDesc;
    }

    public short getOrderIndex() {
        return OrderIndex;
    }

    public String getOperatorID() {
        return OperatorID;
    }

    public Date getModifyTime() {
        return ModifyTime;
    }


    @Override
    public int compareTo(P_ResponsibilityGroup o) {
        if (OrderIndex > o.getOrderIndex())
            return 1;
        else
            return -1;
    }
}
