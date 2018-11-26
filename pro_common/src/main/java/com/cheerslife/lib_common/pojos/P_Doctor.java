package com.cheerslife.lib_common.pojos;

import com.cheerslife.lib_common.pojos.ComPojo;
import com.cheerslife.pojos.AbsPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class P_Doctor extends ComPojo {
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

    @Override
    public String getID() {
        return getOfficeID();
    }

    @Override
    public String getName() {
        return Name;
    }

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
