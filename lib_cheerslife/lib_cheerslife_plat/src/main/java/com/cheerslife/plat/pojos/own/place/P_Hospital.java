package com.cheerslife.plat.pojos.own.place;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/12/19
 * des:
 */
public class P_Hospital implements Initialization, IJsonPojo, Serializable {

    @Override
    public void init(Context cx, Object... params) {
    }

    @JsonProperty
    private String OFFICE_ID;
    @JsonProperty
    private String OFFICE_NAME;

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
