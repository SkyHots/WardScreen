package com.cheerslife.plat.pojos.own.patient;


import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */

public class P_PatientDayListing implements Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private int UUID;

    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private String ChargeItemName;//费用名称
    private String RecordTime;//记录时间
    private String ChargeItemType;//费用类别
    private String Unit;//计量单位
    private float UnitPrice;//单价
    private short Quantity;//数量
    private float Amount;//金额

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getChargeItemName() {
        return ChargeItemName;
    }

    public String getRecordTime() {
        return RecordTime;
    }

    public String getChargeItemType() {
        return ChargeItemType;
    }

    public String getUnit() {
        return Unit;
    }

    public float getUnitPrice() {
        return UnitPrice;
    }

    public short getQuantity() {
        return Quantity;
    }

    public float getAmount() {
        return Amount;
    }
}
