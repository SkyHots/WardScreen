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
}
