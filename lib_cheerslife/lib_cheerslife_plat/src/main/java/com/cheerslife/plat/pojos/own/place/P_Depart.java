package com.cheerslife.plat.pojos.own.place;

import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/26
 * des: 部门
 */
public class P_Depart implements Serializable {

    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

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
