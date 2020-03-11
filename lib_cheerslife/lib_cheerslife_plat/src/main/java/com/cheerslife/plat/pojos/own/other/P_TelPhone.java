package com.cheerslife.plat.pojos.own.other;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2019/2/13
 * des:
 */
public class P_TelPhone implements Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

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
