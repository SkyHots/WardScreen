package com.cheerslife.lib_common.pojos.place;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class P_Bed extends ComPojo {

    private String OfficeID;//OfficeID
    private String HISBedNo;//HIS床位编号
    private String BedNo;//科床号
    private short BedStatus;//床位状态
    private String BedType;//床位类型
    private boolean BedAdded;//是否加床
    private String Commentary;//注释
    private short Order;//床位排序

    public String getOfficeID() {
        return OfficeID;
    }

    public String getHISBedNo() {
        return HISBedNo;
    }

    public String getBedNo() {
        return BedNo;
    }

    public short getBedStatus() {
        return BedStatus;
    }

    public String getBedType() {
        return BedType;
    }

    public boolean isBedAdded() {
        return BedAdded;
    }

    public String getCommentary() {
        return Commentary;
    }

    public short getOrder() {
        return Order;
    }
}
