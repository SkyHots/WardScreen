package com.cheerslife.lib_common.pojos;

import com.cheerslife.pojos.AbsKeyPojo;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/20
 * des: 护士信息
 */
public class NuDoctor extends AbsKeyPojo<String> implements Serializable {
    @Override
    public String getID() {
        return UserID;
    }

    @Override
    public String getName() {
        return Name;
    }


    private String UserID;
    private String Name;
    private String Position;
    private String Level;
    private String HeadUrl;

    public NuDoctor(String userID, String name, String position, String level, String headUrl) {
        this.UserID = userID;
        this.Name = name;
        this.Position = position;
        this.Level = level;
        this.HeadUrl = headUrl;
    }


    public String getPosition() {
        return Position;
    }

    public String getLevel() {
        return Level;
    }

    public String getHeadUrl() {
        return HeadUrl;
    }

    public NuDoctor(String userID, String name, String position, String level, String headUrl
            , String officeName, String sex, String work, String borth, String jobDate, String nation, String education) {
        this.UserID = userID;
        this.Name = name;
        this.Position = position;
        this.Level = level;
        this.HeadUrl = headUrl;

        this.officeName = officeName;
        this.sex = sex;
        this.work = work;
        this.borth = borth;
        this.jobDate = jobDate;
        this.nation = nation;
        this.education = education;
    }

    private String officeName;
    private String sex;
    private String work;
    private String borth;
    private String jobDate;
    private String nation;
    private String education;

    public String getUserID() {
        return UserID;
    }

    public String getOfficeName() {
        return officeName;
    }

    public String getSex() {
        return sex;
    }

    public String getWork() {
        return work;
    }

    public String getBorth() {
        return borth;
    }

    public String getJobDate() {
        return jobDate;
    }

    public String getNation() {
        return nation;
    }

    public String getEducation() {
        return education;
    }
}
