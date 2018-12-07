package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */@RealmClass
public class P_Office implements RealmModel,Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID).hashCode();
    }

    private
    String OfficeID;//科室编号
    private String OfficeName;//科室名称
    private String SpellNo;//拼音码
    private String HISID;//HIS编号
    private String HISOffice;//HIS名称
    private short BedAmount;//床位数
    private String OfficeType;//科室类别
    private String DepartmentType;//部门类型
    private boolean IsSpecial;//是否特殊科室
    private String OperatorID;//操作员编号


    public String getOfficeID() {
        return OfficeID;
    }

    public String getOfficeName() {
        return OfficeName;
    }

    public String getSpellNo() {
        return SpellNo;
    }

    public String getHISID() {
        return HISID;
    }

    public String getHISOffice() {
        return HISOffice;
    }

    public short getBedAmount() {
        return BedAmount;
    }

    public String getOfficeType() {
        return OfficeType;
    }

    public String getDepartmentType() {
        return DepartmentType;
    }

    public boolean isSpecial() {
        return IsSpecial;
    }

    public String getOperatorID() {
        return OperatorID;
    }
}
