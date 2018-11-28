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
 */
@RealmClass
public class P_Bed implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + HISBedNo).hashCode();
    }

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
