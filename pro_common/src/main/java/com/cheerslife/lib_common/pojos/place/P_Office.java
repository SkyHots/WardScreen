package com.cheerslife.lib_common.pojos.place;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class P_Office extends ComPojo {

    private String OfficeID;//科室编号
    private String OfficeName;//科室名称
    private String SpellNo;//拼音码
    private String HISID;//HIS编号
    private String HISOffice;//HIS名称
    private short BedAmount;//床位数
    private String OfficeType;//科室类别
    private String DepartmentType;//部门类型
    private boolean IsSpecial;//是否特殊科室
    private String OperatorID;//操作员编号

    @Override
    public String getID() {
        return getOfficeID();
    }

    @Override
    public String getName() {
        return getOfficeName();
    }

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
