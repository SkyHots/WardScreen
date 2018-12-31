package com.cheerslife.plat.pojos.own.arrange;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/4
 * des:
 */
@RealmClass
public class P_NurseBedInfo implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(UserID + HISBedNo).hashCode();
        OfficeID = (String) params[0];
    }

    @JsonProperty
    private String UserID;//用户编号

    @JsonProperty
    private String HISBedNo;//HIS床号

    private String OfficeID;//科室编号

    public String getUserID() {
        return UserID;
    }

    public String getHISBedNo() {
        return HISBedNo;
    }
}
