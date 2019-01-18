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
import io.realm.annotations.RealmModule;

/**
 * Author:rent
 * date:2018/12/2
 * des:
 */
@RealmClass
public class P_Office implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    public int getUUID() {
        return UUID;
    }

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String OfficeName;
    @JsonProperty
    private String SpellNo;
    @JsonProperty
    private String HISID;
    @JsonProperty
    private String HISOffice;
    @JsonProperty
    private short BedAmount;
    @JsonProperty
    private String OfficeType;
    @JsonProperty
    private String DepartmentType;
    @JsonProperty
    private boolean IsSpecial;
    @JsonProperty
    private String OperatorID;


    public String getOfficeID() {
        return OfficeID;
    }

    public String getOfficeName() {
        return OfficeName != null ? OfficeName : " ";
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public String getHISID() {
        return HISID;
    }

    public String getHISOffice() {
        return HISOffice;
    }

    public short getBedAmount() {
        return BedAmount;
    }

    public String getOfficeType() {
        return OfficeType;
    }

    public String getDepartmentType() {
        return DepartmentType;
    }

    public boolean isSpecial() {
        return IsSpecial;
    }

    public String getOperatorID() {
        return OperatorID;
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
