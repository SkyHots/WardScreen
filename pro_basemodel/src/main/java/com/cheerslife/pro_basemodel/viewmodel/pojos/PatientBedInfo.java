package com.cheerslife.pro_basemodel.viewmodel.pojos;

import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;

import java.util.List;

/**
 * Author:rent
 * date:2019/7/10
 * des:
 */
public class PatientBedInfo {
    public P_DoorBed patient;
    public List<P_PatientMatter> patientEventList;
    public P_PatientStat patientStat;

    public boolean isInfoValid() {
        return patient != null && (patient.getPatientInfo() != null);
    }

}
