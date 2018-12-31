package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:病房信息
 */@RealmClass
public class P_Ward implements RealmModel,Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
     @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(WardID).hashCode();
    }

    private String WardID;//病房ID
    private String OfficeID;//科室ID
    private String WardName;//病房名称
    private short BedAmout;//床位数
    private String WardType;//病房类型
    private String Description;//描述
    private short ShowOrder;//显示顺序

    public String getWardID() {
        return WardID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getWardName() {
        return WardName;
    }

    public short getBedAmout() {
        return BedAmout;
    }

    public String getWardType() {
        return WardType;
    }

    public String getDescription() {
        return Description;
    }

    public short getShowOrder() {
        return ShowOrder;
    }


}
