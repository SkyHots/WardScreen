package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
<<<<<<< HEAD

import java.io.Serializable;
=======
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;
<<<<<<< HEAD

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */@RealmClass
public class P_Office implements RealmModel,Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;

=======
import io.realm.annotations.RealmModule;

/**
 * Author:rent
 * date:2018/12/2
 * des:
 */
@RealmClass
public class P_Office implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    public int getUUID() {
        return UUID;
    }

>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID).hashCode();
    }

<<<<<<< HEAD
    private
    String OfficeID;//科室编号
    private String OfficeName;//科室名称
    private String SpellNo;//拼音码
    private String HISID;//HIS编号
    private String HISOffice;//HIS名称
    private short BedAmount;//床位数
    private String OfficeType;//科室类别
    private String DepartmentType;//部门类型
    private boolean IsSpecial;//是否特殊科室
    private String OperatorID;//操作员编号
=======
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
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7


    public String getOfficeID() {
        return OfficeID;
    }

    public String getOfficeName() {
<<<<<<< HEAD
        return OfficeName;
=======
        return OfficeName != null ? OfficeName : " ";
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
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
<<<<<<< HEAD
=======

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


>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
}
