package com.cheerslife.lib_common.io.clouds.patient;

import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public interface PatientRespone {

    class PatientsInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Patient> DATA;
    }

    class PatientEventRes extends RCRespone {
        @JsonProperty
        public List<P_PatientEvent> DATA;
    }

    class PatientSpendRes extends RCRespone {
        @JsonProperty
        public List<P_PatientCost> DATA;
    }

}
