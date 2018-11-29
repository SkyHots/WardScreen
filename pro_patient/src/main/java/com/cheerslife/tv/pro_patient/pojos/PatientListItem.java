package com.cheerslife.tv.pro_patient.pojos;

import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2018/11/28
 * des:
 */
public class PatientListItem {
    public String bgColor;
    public String bedNo;
    public String patName;
    public String age;
    public String sex;
    public String inHosID;
    public String desc;
    public String costDes;
    public String docName;
    public String docTime;


    public void cloneFromPatient(P_Patient patient) {
        this.bedNo = patient.getBedNO();
        this.patName = patient.getPatientName();
        this.age = String.valueOf(TimeUtils.getAge(patient.getBirthday()));
        this.sex = patient.getGender();
        this.inHosID = patient.getInHosID();
        this.desc = patient.getDescription();
        this.docName = patient.getDoctor();
        this.docTime = TimeUtils.format(patient.getDoctorAdviceOutHosDate(),TimeUtils.SDF_DATE);

    }

    public void cloneFromPatient(P_PatientCost cost){
        this.costDes=cost.getMedicalInsuranceType();
    }
}
