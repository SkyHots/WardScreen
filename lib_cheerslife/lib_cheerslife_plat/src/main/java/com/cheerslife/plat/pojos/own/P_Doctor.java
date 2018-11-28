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
public class P_Doctor implements RealmModel, Initialization,IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DoctorID).hashCode();
    }

    private String DoctorID;//医生编号
    private String OfficeID;//科室编号
    private String HISID;//HIS编号
    private String Name;//姓名
    private String Gender;//性别
    private Date Birthday;//生日
    private String Nation;//民族
    private String Position;//职位
    private String LineLevel;//线级
    private String Phone;//电话
    private String Education;//学历
    private boolean Disabled;//是否停用
    private Date EntryTime;//入职时间
    private String SpellNo;//拼音码
    private boolean IsLunar;//是否阴历
    private String WorkPhoto;//工作照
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
        return WorkPhoto;
    }

    public String getIntroduction() {
        return Introduction;
    }
}
