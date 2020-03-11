package com.cheerslife.plat.pojos.own.nurse;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/12/12
 * des:护士管床
 */
public class P_NurseDocRelationBed implements Serializable {

    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @JsonProperty
    private String UserID;
    @JsonProperty
    private String OfficeID;

    public String getOfficeID() {
        return OfficeID;
    }

    @JsonProperty
    private String HISBedNo;

    public String getUserID() {
        return UserID != null ? UserID : "";
    }

    public String getHISBedNo() {
        return HISBedNo;
    }

    private int UUID = hashCode();

    @JsonProperty
    private boolean IsDeleted;

}
