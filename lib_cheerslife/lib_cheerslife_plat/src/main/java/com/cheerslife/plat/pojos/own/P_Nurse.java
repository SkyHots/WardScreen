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
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
@RealmClass
public class P_Nurse implements RealmModel, Initialization, IJsonPojo, Serializable {

    public int getUUID() {
        return UUID;
    }

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(UserID + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String UserID;//人员编号
    @JsonProperty
    private String OfficeID;//科室编号

    public String getName() {
        return Name != null ? Name : " ";
    }

    @JsonProperty
    private String Name;//姓名
    @JsonProperty
    private String Gender;//性别
    @JsonProperty
    private Date Birthday;//出生日期
    @JsonProperty
    private String Nation;//民族
    @JsonProperty
    private String StaffType;//人员类型
    @JsonProperty
    private String Position;//职称
    @JsonProperty
    private String Level;//层级
    @JsonProperty
    private String HISID;//HIS编号
    @JsonProperty
    private String Phone;//电话
    @JsonProperty
    private boolean IsWork;//是否在线
    @JsonProperty
    private Date VocationalTime;//入职时间
    @JsonProperty
    private String Job;//工作
    @JsonProperty
    private String SpellNo;//拼音码
    @JsonProperty
    private boolean Islunar;//是否阴历
    @JsonProperty
    private String Post;//实习护士
    @JsonProperty
    private Date RegistrationTime;//注册时间
    @JsonProperty
    private String WorkPhoto;//工作照片
    @JsonProperty
    private String Thumbnail;//缩略图
    @JsonProperty
    private String Introduction;//简介


    public String getUserID() {
        return UserID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getGender() {
        return Gender != null ? Gender : " ";
    }

    public Date getBirthday() {
        return Birthday;
    }

    public String getNation() {
        return Nation != null ? Nation : " ";
    }

    public String getStaffType() {
        return StaffType != null ? StaffType : " ";
    }

    public String getPosition() {
        return Position != null ? Position : " ";
    }

    public String getLevel() {
        return Level != null ? Level : "";
    }

    public String getHISID() {
        return HISID != null ? HISID : " ";
    }

    public String getPhone() {
        return Phone;
    }

    public boolean isWork() {
        return IsWork;
    }

    public Date getVocationalTime() {
        return VocationalTime;
    }

    public String getJob() {
        return Job;
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public boolean isIslunar() {
        return Islunar;
    }

    public String getPost() {
        return Post != null ? Post : "";
    }

    public Date getRegistrationTime() {
        return RegistrationTime;
    }

    public String getWorkPhoto() {
        return WorkPhoto != null ? (String.format("http://%s:%s/"+Plat.RES_DEFAULT_PATH, Plat.DEFAULT_HOST, Plat.RES_DEFAULT_PORT)
                + WorkPhoto) : " ";
    }

    //无效
    public String getThumbnail() {
        return Thumbnail != null ? (String.format("http://%s:%s/api/resourceCenter", Plat.DEFAULT_HOST, Plat.DEFAULT_PORT)
                + Thumbnail) : " ";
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
@Ignore
    public AuxSub auxSub;
    //附加信息
    public static class AuxSub {
        public AuxSub(boolean isLeader) {
            this.isLeader = isLeader;
        }
        @Ignore
        public boolean isLeader;//是否护士长
    }
}