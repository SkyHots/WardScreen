package com.cheerslife.plat.pojos.own.place;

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
 * date:2018/11/26
 * des:病房信息
 */
public class P_Ward implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    public boolean isNew() {
        return isNew;
    }
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(WardID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private String WardID;//病房ID
    @JsonProperty
    private String OfficeID;//科室ID
    @JsonProperty
    private String WardName;//病房名称
    @JsonProperty
    private short BedAmout;//床位数
    @JsonProperty
    private String WardType;//病房类型
    @JsonProperty
    private short ShowOrder;//显示顺序

    public String getWardID() {
        return WardID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getWardName() {
        return WardName;
    }

    public short getBedAmout() {
        return BedAmout;
    }

    public String getWardType() {
        return WardType;
    }


    public short getShowOrder() {
        return ShowOrder;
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
