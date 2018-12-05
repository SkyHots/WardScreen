package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.plat.pojos.ResultCodeManager;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_NurseBedInfo;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class RCRespone implements IJsonPojo {
    @JsonProperty
    public Integer CODE;

    @JsonProperty
    public String MESSAGE;

    public boolean isSuccess() {
        return ResultCodeManager.isSuccessRC(CODE);
    }


    public static class PatientsInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Patient> DATA;
    }

    public static class PatientEventRes extends RCRespone {
        @JsonProperty
        public List<P_PatientEvent> DATA;
    }

    public static class PatientSpendRes extends RCRespone {
        @JsonProperty
        public List<P_PatientCost> DATA;
    }

    public static class ConfigInfoRes extends RCRespone {
        @JsonProperty
        public Map<String, P_ColorConfig> DATA;
    }

    public static class OfficeInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Office> DATA;
    }

    public static class BedInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Bed> DATA;
    }

    public static class EduInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseEdu> DATA;
    }

    public static class DoctorInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Doctor> DATA;
    }

    public static class NurseInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Nurse> DATA;
    }

    public static class NurseGroupInfoRes extends RCRespone {
        @JsonProperty
        public List<P_UserGroup> DATA;
    }

    public static class NurseBedGroupInfoRes extends RCRespone {
        @JsonProperty
        public List<P_GroupBedRelation> DATA;
    }

    public static class NurseBedInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseBedInfo> DATA;
    }

    public static class NursePlanThreeSchedule extends RCRespone {
        @JsonProperty
        public List<P_ThreePlanSchedule> DATA;
    }

}
