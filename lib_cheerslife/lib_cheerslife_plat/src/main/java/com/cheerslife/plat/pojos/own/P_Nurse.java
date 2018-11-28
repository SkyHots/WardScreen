package com.cheerslife.plat.pojos.own;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */@RealmClass
public class P_Nurse implements RealmModel,Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(UserID+OfficeID).hashCode();
    }
    private String UserID;//人员编号
    private String OfficeID;//科室编号
    private String Name;//姓名
    private String Gender;//性别
    private Date Birthday;//出生日期
    private String Nation;//民族
    private String StaffType;//人员类型
    private String Position;//职称
    private String Level;//线级
    private String HISID;//HIS编号
    private String Phone;//电话
    private boolean IsWork;//是否在线
    private Date VocationalTime;//入职时间
    private String Job;//工作
    private String SpellNo;//拼音码
    private boolean Islunar;//是否阴历
    private Date RegistrationTime;//注册时间
    private String WorkPhoto;//工作照片
    private String Thumbnail;//缩略图
    private String Introduction;//简介


    public String getUserID() {
        return UserID;
    }

    public String getOfficeID() {
        return OfficeID;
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

    public String getStaffType() {
        return StaffType;
    }

    public String getPosition() {
        return Position;
    }

    public String getLevel() {
        return Level;
    }

    public String getHISID() {
        return HISID;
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

    public Date getRegistrationTime() {
        return RegistrationTime;
    }

    public String getWorkPhoto() {
        return WorkPhoto;
    }

    public String getThumbnail() {
        return Thumbnail;
    }

    public String getIntroduction() {
        return Introduction;
    }
}
