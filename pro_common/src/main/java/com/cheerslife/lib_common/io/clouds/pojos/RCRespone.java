package com.cheerslife.lib_common.io.clouds.pojos;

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

    public static class NurseItemInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseItem> DATA;
    }

    public static class NurseItemRecordInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseItemRecord> DATA;
    }

    public static class NurseItemRecordDetailInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseItemRecordDetail> DATA;
    }

    public static class NurseTempItemInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseTempItem> DATA;
    }

    public static class NurseTempItemConditionInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseTempItemCondition> DATA;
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

    public static class DutyDoctorInfoRes extends RCRespone {
        @JsonProperty
        public List<P_DoctorDuty> DATA;
    }

    public static class BedExchangeInfoRes extends RCRespone {
        @JsonProperty
        public List<P_BedExchange> DATA;
    }

    public static class NoteInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Note> DATA;
    }

    public static class ReceiptInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Receipt> DATA;
    }

    public static class TelPhoneInfoRes extends RCRespone {
        @JsonProperty
        public List<P_TelPhone> DATA;
    }

    public static class ScheduleTypeInfoRes extends RCRespone {
        @JsonProperty
        public List<P_ScheduleType> DATA;
    }

    public static class SchedulingInfoRes extends RCRespone {
        @JsonProperty
        public List<P_SchedulingInfo> DATA;
    }

    public static class ResponsibilityGroupInfoRes extends RCRespone {
        @JsonProperty
        public List<P_ResponsibilityGroup> DATA;
    }

    public static class BedFileByUserInfoRes extends RCRespone {
        @JsonProperty
        public List<P_NurseDocRelationBed> DATA;
    }


    public static class NurseItemExeRecordInfoRes extends RCRespone {
        @JsonProperty
        public List<P_RemindData> DATA;
    }

    public static class BindInternetThingsPatient extends RCRespone {
        @JsonProperty
        public List<P_BindPatient> DATA;
    }

    public static class DocAdviceInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Advice> DATA;
    }

    public static class PatientAllSignDetailRecordInfoRes extends RCRespone {
        @JsonProperty
        public Sub DATA;

        public static class Sub {
            @JsonProperty
            public List<P_PatientRecord> Table;
        }
    }


    public static class HospitalNameInfoRes extends RCRespone {
        @JsonProperty
        public P_Hospital DATA;
    }

    public static class OfficeNamesInfoRes extends RCRespone {
        @JsonProperty
        public List<P_Hospital> DATA;
    }


    public static class LikeEduLesson extends RCRespone {
        @JsonProperty
        public int DATA;
    }

    public static class FindSchedulingRecordVMs extends RCRespone {

        @JsonProperty
        public List<P_WeekSchedule> DATA;
    }

    public static class GetPdfFormatRes extends RCRespone {
        @JsonProperty
        public String DATA;
    }

    public static class FindGenericDictionaryRes extends RCRespone {
        @JsonProperty
        public List<P_NursePosAndLevel> DATA;
    }

    public static class FindSignsDetailRecordRes extends RCRespone {
        @JsonProperty
        public List<P_NurseTempInfoRes> DATA;
    }

    public static class GetAllSignsNameAsToColumnsRes extends RCRespone {
        @JsonProperty
        public List<P_PatientItemRecord> DATA;
    }

    public static class GetOfficeConfigRes extends RCRespone{
        @JsonProperty
        public List<P_FindOfficeConfig> DATA;
    }

}
