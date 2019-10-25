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

    @JsonProperty
    private String OFFICE_ID;

    @JsonProperty
    private String OFFICE_NAME;
    @JsonProperty
    private boolean IsDeleted;//是否删除

    public String getOfficeID() {
        return OFFICE_ID;
    }

    public String getOfficeName() {
        return OFFICE_NAME != null ? OFFICE_NAME : "";
    }


    public void setOfficeID(String officeID) {
        OFFICE_ID = officeID;
    }

    public void setOfficeName(String officeName) {
        OFFICE_NAME = officeName;
    }
}
