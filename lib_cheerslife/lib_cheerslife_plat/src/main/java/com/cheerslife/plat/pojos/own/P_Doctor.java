package com.cheerslife.plat.pojos.own;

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
 * date:2018/11/26
 * des:
 */
@RealmClass
public class P_Doctor implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DoctorID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String DoctorID;//医生编号
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String HISID;//HIS编号

    public String getDoctorID() {
        return DoctorID;
    }

    public String getName() {
        return Name != null ? Name : "";
    }

    @JsonProperty
    private String Name;//姓名
    @JsonProperty
    private String Gender;//性别
    @JsonProperty
    private Date Birthday;//生日
    @JsonProperty
    private String Nation;//民族
    @JsonProperty
    private String Position;//职位
    @JsonProperty
    private String LineLevel;//线级
    @JsonProperty
    private String Phone;//电话
    @JsonProperty
    private String Education;//学历
    @JsonProperty
    private boolean Disabled;//是否停用
    @JsonProperty
    private Date EntryTime;//入职时间
    @JsonProperty
    private String SpellNo;//拼音码
    @JsonProperty
    private boolean IsLunar;//是否阴历
    @JsonProperty
    private String WorkPhoto;//工作照
    @JsonProperty
    private String Introduction;//简介


    public String getOfficeID() {
        return OfficeID;
    }

    public String getHISID() {
        return HISID;
    }

    public String getGender() {
        return Gender;
    }

    public Date getBirthday() {
        return Birthday;
    }

    public String getNation() {
        return Nation;
    }

    public String getPosition() {
        return Position;
    }

    public String getLineLevel() {
        return LineLevel;
    }

    public String getPhone() {
        return Phone;
    }

    public String getEducation() {
        return Education;
    }

    public boolean isDisabled() {
        return Disabled;
    }

    public Date getEntryTime() {
        return EntryTime;
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public boolean isLunar() {
        return IsLunar;
    }

    public String getWorkPhoto() {
        return WorkPhoto != null ? (String.format("http://%s:%s", Plat.DEFAULT_HOST, Plat.DEFAULT_PORT)
                + WorkPhoto) : " ";
    }

    public String getIntroduction() {
        return Introduction;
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
