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
 * des: 部门
 */
@RealmClass
public class P_Depart implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DepartmentID).hashCode();
    }

    private String DepartmentID;//部门编号
    private String DepartmentName;//部门名称
    private String SpellNo;//拼音码
    private String DepartmentType;//部门类型


    public String getDepartmentID() {
        return DepartmentID;
    }

    public String getDepartmentName() {
        return DepartmentName;
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public String getDepartmentType() {
        return DepartmentType;
    }
}
