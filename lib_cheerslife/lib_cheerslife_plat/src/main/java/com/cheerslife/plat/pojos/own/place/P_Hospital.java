package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/12/19
 * des:
 */
public class P_Hospital implements Initialization, IJsonPojo, Serializable {
    boolean isNew = true;


    public boolean isNew() {
        return isNew;
    }
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }


    public String getHospitalName() {
        return HospitalName != null ? HospitalName : " ";
    }

    @JsonProperty
    private String HospitalName;

    @JsonProperty
    private String OrgNo;

    @JsonProperty
    private String Version;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private String OfficeName;
    @JsonProperty
    private boolean IsDeleted;//是否删除

    public String getOfficeID() {
        return OfficeID;
    }

    public String getOfficeName() {
        return OfficeName != null ? OfficeName : "";
    }


    public void setOfficeID(String officeID) {
        OfficeID = officeID;
    }

    public void setOfficeName(String officeName) {
        OfficeName = officeName;
    }
}
