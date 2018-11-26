package com.cheerslife.lib_common.pojos.place;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des: 部门
 */
public class P_Depart extends ComPojo {

    private String DepartmentID;//部门编号
    private String DepartmentName;//部门名称
    private String SpellNo;//拼音码
    private String DepartmentType;//部门类型

    @Override
    public String getID() {
        return getDepartmentID();
    }

    @Override
    public String getName() {
        return getDepartmentName();
    }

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
