package com.cheerslife.tv.pro_patient.pojos;

import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.utils.api.TimeUtils;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/28
 * des:
 */
public class BedPatientListItem {
    public int UUID;
    public String bgColor;
    public String bedNo;
    public String patName;
    public String level;
    public String age;
    public String sex;
    public String inHosID;
    public String desc;
    public String costDes;
    public String docName;
    public String docTime;
    public String patientStatus;//病危 病重


    public void setEventList(List<P_PatientEvent> eventList) {
        this.eventList = eventList;
    }

    public List<P_PatientEvent> eventList;


    public void cloneFromPatient(P_Patient patient) {
        this.UUID = patient.getUUID();
        this.bedNo = patient.getBedNO();
        this.patName = patient.getPatientName();
        this.level = patient.getNurseLevel();
        this.age = String.valueOf(TimeUtils.getAge(patient.getBirthday()));
        this.sex = patient.getGender();
        this.inHosID = patient.getInHosID();
        this.desc = patient.getDiagnosis();
        this.docName = patient.getDoctor();
        this.docTime = TimeUtils.format(patient.getInHosDate(), TimeUtils.SDF_DATE);

    }

    public void cloneFromPatient(P_PatientCost cost) {
        this.costDes = cost.getMedicalInsuranceType();
    }
}
