package com.cheerslife.tv.pro_message.pojos;

import com.cheerslife.lib_common.adapter.MultiEntity;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PatientInfoPojo extends MultiEntity {
    @JsonProperty
    private String DataState = "";
    @JsonProperty
    private String BedNo = "";
    @JsonProperty
    private String PatientName = "";
    @JsonProperty
    private String PatientState = "";
    @JsonProperty
    private int InHosState;

    public String getDataState() {
        return DataState;
    }

    public void setDataState(String dataState) {
        DataState = dataState;
    }

    public String getBedNo() {
        return BedNo;
    }

    public void setBedNo(String bedNo) {
        BedNo = bedNo;
    }

    public String getPatientName() {
        return PatientName;
    }

    public void setPatientName(String patientName) {
        PatientName = patientName;
    }

    public String getPatientState() {
        return PatientState;
    }

    public void setPatientState(String patientState) {
        PatientState = patientState;
    }

    public int getInHosState() {
        return InHosState;
    }

    public void setInHosState(int inHosState) {
        InHosState = inHosState;
    }
}
