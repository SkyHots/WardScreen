package com.cheerslife.plat.pojos.own.door;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;


/**
 * Author:rent
 * date:2019/7/18
 * des:
 */
public class P_PatientStat implements Serializable {

    private int UUID;
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String InHosID;
    @JsonProperty
    private short InHosTimes;
    @JsonProperty
    private short Status;
    @JsonProperty
    private boolean IsDeleted;
    private String OFFWARD;

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public short getStatus() {
        return Status;
    }

    public void setStatus(short status) {
        Status = status;
    }
}
