package com.cheerslife.plat.pojos.own.other;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/2/13
 * des:
 */
@RealmClass
public class P_TelPhone implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String PhoneBookID;
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String GroupName;
    @JsonProperty
    private String UserName;
    @JsonProperty
    private String SpellNo;
    @JsonProperty
    private String Telephone;
    @JsonProperty
    private String OtherTelephone;
    @JsonProperty
    private String Remark;
    @JsonProperty
    private String CreateTime;
    @JsonProperty
    private String CreatedBy;
    @JsonProperty
    private String ModifyTime;
    @JsonProperty
    private String ModifiedBy;

    public String getPhoneBookID() {
        return PhoneBookID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getGroupName() {
        return GroupName;
    }

    public String getUserName() {
        return UserName != null ? UserName : "";
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public String getTelephone() {
        return Telephone != null ? Telephone : "";
    }

    public String getOtherTelephone() {
        return OtherTelephone != null ? OtherTelephone : "";
    }

    public String getRemark() {
        return Remark;
    }

    public String getCreateTime() {
        return CreateTime;
    }

    public String getCreatedBy() {
        return CreatedBy;
    }

    public String getModifyTime() {
        return ModifyTime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }
}
