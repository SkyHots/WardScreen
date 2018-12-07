package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
<<<<<<< HEAD
=======
import com.fasterxml.jackson.annotation.JsonProperty;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7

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
<<<<<<< HEAD
    }

    private String OfficeID;//OfficeID
    private String HISBedNo;//HIS床位编号
    private String BedNo;//科床号
    private short BedStatus;//床位状态
    private String BedType;//床位类型
    private boolean BedAdded;//是否加床
    private String Commentary;//注释
=======
        orderindex = (short) params[0];
    }

    private short orderindex;//服务端返回集合默认顺序

    public short getOrderindex() {
        return orderindex;
    }

    @JsonProperty
    private String OfficeID;//OfficeID
    @JsonProperty
    private String HISBedNo;//HIS床位编号
    @JsonProperty
    private String BedNo;//科床号
    @JsonProperty
    private short BedStatus;//床位状态
    @JsonProperty
    private String BedType;//床位类型
    @JsonProperty
    private boolean BedAdded;//是否加床
    @JsonProperty
    private String Commentary;//注释
    @JsonProperty
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
    private short Order;//床位排序

    public String getOfficeID() {
        return OfficeID;
    }

    public String getHISBedNo() {
        return HISBedNo;
    }

    public String getBedNo() {
<<<<<<< HEAD
        return BedNo;
=======
        return BedNo != null ? BedNo : " ";
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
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
