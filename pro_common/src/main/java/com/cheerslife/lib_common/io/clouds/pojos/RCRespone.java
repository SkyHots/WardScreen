package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.lib_common.io.clouds.pojos.mq.RegistResponse;
import com.cheerslife.plat.pojos.ResultCodeManager;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_NurseBedInfo;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.plat.pojos.own.nurse.P_NurseDocRelationBed;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NursePosAndLevel;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempInfoRes;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.other.P_Receipt;
import com.cheerslife.plat.pojos.own.other.P_TelPhone;
import com.cheerslife.plat.pojos.own.patient.P_Advice;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.patient.P_PatientItemRecord;
import com.cheerslife.plat.pojos.own.patient.P_PatientRecord;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityGroup;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.cheerslife.plat.pojos.own.schedule.P_SchedulingInfo;
import com.cheerslife.plat.pojos.own.schedule.P_WeekSchedule;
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
    public int CODE;

    @JsonProperty
    public String MESSAGE;

    public boolean isSuccess() {
        return ResultCodeManager.isSuccessRC(CODE);
    }

    public static class ServerTimeRes extends RCRespone {
        @JsonProperty
        public Map<String, Object> DATA;
    }

    public static class OfficeNamesInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Hospital> DATA;
    }

    public static class WardNamesInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Ward> DATA;
    }

    public static class DoorWayBedNoListInfoRes extends RCRespone {
        @JsonProperty
        public List<P_DoorBed> DATA;
    }

    public static class ConfigInfoRes extends RCRespone {
        @JsonProperty
        public Map<String, P_ColorConfig> DATA;
    }

    public static class GetOfficeConfigRes extends RCRespone {
        @JsonProperty
        public List<P_FindOfficeConfig> DATA;
    }

    public static class GetIntroInfoRes extends RCRespone {
        @JsonProperty
        public List<P_DoorIntro> DATA;
    }

    public static class GetScreenMQ extends RCRespone {
        @JsonProperty
        public RegistResponse DATA;
    }

    public static class PatientsInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Patient> DATA;
    }

    public static class PatientEventRes extends RCRespone {
        @JsonProperty
        public List<P_PatientEvent> DATA;
    }
}
