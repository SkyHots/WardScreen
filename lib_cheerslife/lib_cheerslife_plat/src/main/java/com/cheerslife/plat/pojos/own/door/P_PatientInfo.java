package com.cheerslife.plat.pojos.own.door;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.Expose;

import java.io.Serializable;
import java.util.List;


/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
public class P_PatientInfo implements Serializable {


    /**
     * InHosID : 0001223420
     * InHosTimes : 1
     * PatientName : 钟*平
     * Gender : 男
     * Birthday : -587980800
     * Nation : 汉
     * NurseLevel : 2
     * Diagnosis : 甲状腺结节
     * InHosDate : 1578875149
     * PatientCondition : 0
     * PatientFileNO : null
     * OutHosDate : 0
     * InHosState : 0
     * Age : 68岁
     * HisBedNo : null
     * WardID : null
     * ContactPhone : 13621916441
     * BedState : 0
     * Status : {"Diet":null,"AllergyArray":[],"NursingStatus":[{"StatusName":"压疮评分","StatusValue":"18","NurseType":"压疮",
     * "StatusType":1,"FontIcon":null,"FontColor":null},{"StatusName":"导管评分","StatusValue":"2","NurseType":"导管","StatusType":1,
     * "FontIcon":null,"FontColor":null}]}
     * CostState : {"MedicalInsuranceType":"退休医保","PrepaymentAmount":10000,"TotalConsumeAmount":21653,"BalanceAmount":-11653,
     * "IsArrears":true}
     */

    @Expose
    @JsonProperty
    private String InHosID;
    @JsonProperty
    private int InHosTimes;
    @Expose
    @JsonProperty
    private String PatientName;
    @Expose
    @JsonProperty
    private String Gender;
    @JsonProperty
    private int Birthday;
    @JsonProperty
    private String Nation;
    @JsonProperty
    private int NurseLevel;
    @JsonProperty
    private String Diagnosis;
    @Expose
    @JsonProperty
    private int InHosDate;
    @JsonProperty
    private int PatientCondition;
    @JsonProperty
    private Object PatientFileNO;
    @JsonProperty
    private int OutHosDate;
    @JsonProperty
    private int InHosState;
    @JsonProperty
    private String Age;
    @JsonProperty
    private Object HisBedNo;
    @JsonProperty
    private Object WardID;
    @JsonProperty
    private String ContactPhone;
    @JsonProperty
    private int BedState;
    @JsonProperty
    private StatusBean Status;
    @JsonProperty
    private CostStateBean CostState;

    public String getInHosID() { return InHosID;}

    public void setInHosID(String InHosID) { this.InHosID = InHosID;}

    public int getInHosTimes() { return InHosTimes;}

    public void setInHosTimes(int InHosTimes) { this.InHosTimes = InHosTimes;}

    public String getPatientName() { return PatientName;}

    public void setPatientName(String PatientName) { this.PatientName = PatientName;}

    public String getGender() { return Gender;}

    public void setGender(String Gender) { this.Gender = Gender;}

    public int getBirthday() { return Birthday;}

    public void setBirthday(int Birthday) { this.Birthday = Birthday;}

    public String getNation() { return Nation;}

    public void setNation(String Nation) { this.Nation = Nation;}

    public int getNurseLevel() { return NurseLevel;}

    public String getNurseLevelString() {
        String level;
        switch (NurseLevel) {
            case 1:
                level = "一级护理";
                break;
            case 2:
                level = "二级护理";
                break;
            case 3:
                level = "三级护理";
                break;
            case 4:
                level = "特级护理";
                break;
            default:
                level = "其他护理";
                break;
        }
        return level;
    }

    public void setNurseLevel(int NurseLevel) { this.NurseLevel = NurseLevel;}

    public String getDiagnosis() { return Diagnosis;}

    public void setDiagnosis(String Diagnosis) { this.Diagnosis = Diagnosis;}

    public int getInHosDate() { return InHosDate;}

    public void setInHosDate(int InHosDate) { this.InHosDate = InHosDate;}

    public int getPatientCondition() { return PatientCondition;}

    public void setPatientCondition(int PatientCondition) { this.PatientCondition = PatientCondition;}

    public Object getPatientFileNO() { return PatientFileNO;}

    public void setPatientFileNO(Object PatientFileNO) { this.PatientFileNO = PatientFileNO;}

    public int getOutHosDate() { return OutHosDate;}

    public void setOutHosDate(int OutHosDate) { this.OutHosDate = OutHosDate;}

    public int getInHosState() { return InHosState;}

    public void setInHosState(int InHosState) { this.InHosState = InHosState;}

    public String getAge() { return Age;}

    public void setAge(String Age) { this.Age = Age;}

    public Object getHisBedNo() { return HisBedNo;}

    public void setHisBedNo(Object HisBedNo) { this.HisBedNo = HisBedNo;}

    public Object getWardID() { return WardID;}

    public void setWardID(Object WardID) { this.WardID = WardID;}

    public String getContactPhone() { return ContactPhone;}

    public void setContactPhone(String ContactPhone) { this.ContactPhone = ContactPhone;}

    public int getBedState() { return BedState;}

    public void setBedState(int BedState) { this.BedState = BedState;}

    public StatusBean getStatus() { return Status;}

    public void setStatus(StatusBean Status) { this.Status = Status;}

    public CostStateBean getCostState() { return CostState;}

    public void setCostState(CostStateBean CostState) { this.CostState = CostState;}

    public static class StatusBean {
        /**
         * Diet : null
         * AllergyArray : []
         * NursingStatus : [{"StatusName":"压疮评分","StatusValue":"18","NurseType":"压疮","StatusType":1,"FontIcon":null,
         * "FontColor":null},{"StatusName":"导管评分","StatusValue":"2","NurseType":"导管","StatusType":1,"FontIcon":null,
         * "FontColor":null}]
         */

        @JsonProperty
        private Object Diet;
        @JsonProperty
        private List<?> AllergyArray;
        @JsonProperty
        private List<NursingStatusBean> NursingStatus;

        public Object getDiet() { return Diet;}

        public void setDiet(Object Diet) { this.Diet = Diet;}

        public List<?> getAllergyArray() { return AllergyArray;}

        public void setAllergyArray(List<?> AllergyArray) { this.AllergyArray = AllergyArray;}

        public List<NursingStatusBean> getNursingStatus() { return NursingStatus;}

        public void setNursingStatus(List<NursingStatusBean> NursingStatus) { this.NursingStatus = NursingStatus;}

        public static class NursingStatusBean {
            /**
             * StatusName : 压疮评分
             * StatusValue : 18
             * NurseType : 压疮
             * StatusType : 1
             * FontIcon : null
             * FontColor : null
             */

            @JsonProperty
            private String StatusName;
            @JsonProperty
            private String StatusValue;
            @JsonProperty
            private String NurseType;
            @JsonProperty
            private int StatusType;
            @JsonProperty
            private Object FontIcon;
            @JsonProperty
            private Object FontColor;

            public String getStatusName() { return StatusName;}

            public void setStatusName(String StatusName) { this.StatusName = StatusName;}

            public String getStatusValue() { return StatusValue;}

            public void setStatusValue(String StatusValue) { this.StatusValue = StatusValue;}

            public String getNurseType() { return NurseType;}

            public void setNurseType(String NurseType) { this.NurseType = NurseType;}

            public int getStatusType() { return StatusType;}

            public void setStatusType(int StatusType) { this.StatusType = StatusType;}

            public Object getFontIcon() { return FontIcon;}

            public void setFontIcon(Object FontIcon) { this.FontIcon = FontIcon;}

            public Object getFontColor() { return FontColor;}

            public void setFontColor(Object FontColor) { this.FontColor = FontColor;}
        }
    }

    public static class CostStateBean {
        /**
         * MedicalInsuranceType : 退休医保
         * PrepaymentAmount : 10000.0
         * TotalConsumeAmount : 21653.0
         * BalanceAmount : -11653.0
         * IsArrears : true
         */

        @JsonProperty
        private String MedicalInsuranceType;
        @JsonProperty
        private double PrepaymentAmount;
        @JsonProperty
        private double TotalConsumeAmount;
        @JsonProperty
        private double BalanceAmount;
        @JsonProperty
        private boolean IsArrears;

        public String getMedicalInsuranceType() { return MedicalInsuranceType;}

        public void setMedicalInsuranceType(String MedicalInsuranceType) { this.MedicalInsuranceType = MedicalInsuranceType;}

        public double getPrepaymentAmount() { return PrepaymentAmount;}

        public void setPrepaymentAmount(double PrepaymentAmount) { this.PrepaymentAmount = PrepaymentAmount;}

        public double getTotalConsumeAmount() { return TotalConsumeAmount;}

        public void setTotalConsumeAmount(double TotalConsumeAmount) { this.TotalConsumeAmount = TotalConsumeAmount;}

        public double getBalanceAmount() { return BalanceAmount;}

        public void setBalanceAmount(double BalanceAmount) { this.BalanceAmount = BalanceAmount;}

        public boolean isIsArrears() { return IsArrears;}

        public void setIsArrears(boolean IsArrears) { this.IsArrears = IsArrears;}
    }
}
