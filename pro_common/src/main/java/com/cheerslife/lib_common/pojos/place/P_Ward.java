package com.cheerslife.lib_common.pojos.place;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:病房信息
 */
public class P_Ward extends ComPojo {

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

    @Override
    public String getID() {
        return getWardID();
    }

    @Override
    public String getName() {
        return getWardName();
    }


}
