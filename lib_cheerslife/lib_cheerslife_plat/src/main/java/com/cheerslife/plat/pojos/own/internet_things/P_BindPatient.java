package com.cheerslife.plat.pojos.own.internet_things;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class P_BindPatient extends RealmObject {

    public static final int FILTER_ALL = 0;
    public static final int FILTER_TEMPERATURE = 1;
    public static final int FILTER_MATTRESS = 2;
    public static final int FILTER_INFUSION = 3;
    public static final int FILTER_VITAL_SIGNS = 4;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    @JsonProperty
    @PrimaryKey
    private String BedNo = "";
    @JsonProperty
    private String HisBedNo = "";
    @JsonProperty
    private String OfficeID = "";
    @JsonProperty
    private String InHosID = "";
    @JsonProperty
    private String InHosTimes = "";
    @JsonProperty
    private String PatientName = "";
    @JsonProperty
    private String Gender = "";
    @JsonProperty
    private P_InfusionMonitoring InfusionMonitoringInstrument;
    @JsonProperty
    private P_ElectronicClinicalThermometer ElectronicClinicalThermometer;
    @JsonProperty
    private P_IntelligentMattress IntelligentMattess;
    @JsonProperty
    private P_VitalSignsCollector MultiSignAcquisitionInstrument;

    private int filterType;

    public int getFilterType() {
        return filterType;
    }

    public void setFilterType(int filterType) {
        this.filterType = filterType;
    }

    public String getBedNo() {
        return BedNo != null ? BedNo : "";
    }

    public void setBedNo(String BedNo) {
        this.BedNo = BedNo;
    }

    public String getHisBedNo() {
        return HisBedNo;
    }

    public void setHisBedNo(String HisBedNo) {
        this.HisBedNo = HisBedNo;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public void setOfficeID(String OfficeID) {
        this.OfficeID = OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public void setInHosID(String InHosID) {
        this.InHosID = InHosID;
    }

    public String getInHosTimes() {
        return InHosTimes;
    }

    public void setInHosTimes(String InHosTimes) {
        this.InHosTimes = InHosTimes;
    }

    public String getPatientName() {
        return PatientName;
    }

    public void setPatientName(String PatientName) {
        this.PatientName = PatientName;
    }

    public String getGender() {
        return Gender;
    }

    public void setGender(String Gender) {
        this.Gender = Gender;
    }

    public P_InfusionMonitoring getInfusionMonitoringInstrument() {
        return InfusionMonitoringInstrument;
    }

    public void setInfusionMonitoringInstrument(P_InfusionMonitoring InfusionMonitoringInstrument) {
        this.InfusionMonitoringInstrument = InfusionMonitoringInstrument;
    }

    public P_ElectronicClinicalThermometer getElectronicClinicalThermometer() {
        return ElectronicClinicalThermometer;
    }

    public void setElectronicClinicalThermometer(P_ElectronicClinicalThermometer ElectronicClinicalThermometer) {
        this.ElectronicClinicalThermometer = ElectronicClinicalThermometer;
    }

    public P_IntelligentMattress getIntelligentMattress() {
        return IntelligentMattess;
    }

    public void setIntelligentMattress(P_IntelligentMattress IntelligentMattress) {
        this.IntelligentMattess = IntelligentMattress;
    }

    public P_VitalSignsCollector getMultiSignAcquisitionInstrument() {
        return MultiSignAcquisitionInstrument;
    }

    public void setMultiSignAcquisitionInstrument(P_VitalSignsCollector multiSignAcquisitionInstrument) {
        MultiSignAcquisitionInstrument = multiSignAcquisitionInstrument;
    }
}
