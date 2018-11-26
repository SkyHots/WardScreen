package com.cheerslife.tv.pro_patient.pojos;

/**
 * Author:rent
 * date:2018/11/24
 * des:
 */
public class PatientInfo {

    public int NO;
    public String name;
    public int age;
    public String sex;
    public String patID;
    public String desc;
    public String LOT_Risk;
    public String MedicalType;
    public String docNmae;
    public String docTime;

    public PatientInfo(int NO, String name, int age, String sex, String patID, String desc, String LOT_Risk, String medicalType, String docNmae, String docTime) {
        this.NO = NO;
        this.name = name;
        this.age = age;
        this.sex = sex;
        this.patID = patID;
        this.desc = desc;
        this.LOT_Risk = LOT_Risk;
        MedicalType = medicalType;
        this.docNmae = docNmae;
        this.docTime = docTime;
    }

}
