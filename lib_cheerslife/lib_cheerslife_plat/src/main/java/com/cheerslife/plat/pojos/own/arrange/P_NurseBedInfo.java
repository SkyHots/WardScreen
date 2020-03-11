package com.cheerslife.plat.pojos.own.arrange;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;


/**
 * Author:rent
 * date:2018/12/4
 * des:
 */
public class P_NurseBedInfo implements Serializable {

    private int UUID;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();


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
