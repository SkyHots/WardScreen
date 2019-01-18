package com.cheerslife.plat.pojos.own.arrange;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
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
 * date:2018/12/3
 * des:
 */
@RealmClass
public class P_GroupBedRelation implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(UserGroupID + HISBedNo + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String UserGroupID;//分组编号
    @JsonProperty
    private String HISBedNo;//HIS床位号
    @JsonProperty
    private String OfficeID;//科室编号

    public String getUserGroupID() {
        return UserGroupID;
    }

    public String getHISBedNo() {
        return HISBedNo;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    @JsonProperty
    private String CreatedBy;//建人
    @JsonProperty
    private Date Createtime;//创建时间
    @JsonProperty
    private String ModifiedBy;//修改人
    @JsonProperty
    private Date ModifyTime;//修改时间2
    @JsonProperty
    private boolean IsDeleted;//是否删除

    public String getCreatedBy() {
        return CreatedBy;
    }

    public Date getCreatetime() {
        return Createtime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }

    public Date getModifyTime() {
        return ModifyTime;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }

}
