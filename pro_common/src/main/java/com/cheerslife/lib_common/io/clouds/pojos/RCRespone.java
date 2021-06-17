package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.lib_common.io.clouds.pojos.mq.RegistResponse;
import com.cheerslife.plat.pojos.ResultCodeManager;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.ServerTimePoji;
import com.cheerslife.plat.pojos.own.SystemConfig;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientDayListing;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.patient.P_PatientTask;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Ward;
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

    public static class ServerTime extends RCRespone {
        @JsonProperty
        public ServerTimePoji DATA;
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

    public static class GetSysConfigRes extends RCRespone {
        @JsonProperty
        public List<SystemConfig> DATA;
    }

    public static class GetIntroInfoRes extends RCRespone {
        @JsonProperty
        public List<P_DoorIntro> DATA;
    }

    public static class GetOfficeNavigationRes extends RCRespone {
        @JsonProperty
        public String DATA;
    }

    public static class GetScreenMQ extends RCRespone {
        @JsonProperty
        public RegistResponse DATA;
    }

    public static class PatientEventRes extends RCRespone {
        @JsonProperty
        public List<P_PatientEvent> DATA;
    }

    public static class DoorWayBedNoInfoRes extends RCRespone {
        @JsonProperty
        public P_DoorBed DATA;
    }

    public static class BedMatterListInfoRes extends RCRespone {
        @JsonProperty
        public List<P_PatientMatter> DATA;
    }

    public static class PatientStateRespone extends RCRespone {
        @JsonProperty
        public P_PatientStat DATA;
    }

    public static class PatientCostRespone extends RCRespone {
        @JsonProperty
        public P_PatientCost DATA;
    }

    public static class PatientDayListingRespone extends RCRespone {
        @JsonProperty
        public List<P_PatientDayListing> DATA;
    }

    public static class PatientTaskListRespone extends RCRespone {
        @JsonProperty
        public List<P_PatientTask> DATA;
    }

    public static class UpdatePatientStateRespone extends RCRespone {
        @JsonProperty
        public boolean DATA;
    }

    public static class LogResponse extends RCRespone {
        @JsonProperty
        public boolean DATA;
    }

    public static class ScreenConfigResponse extends RCRespone {
        @JsonProperty
        public RCRequest.ScreenConfig DATA;
    }

    public static class ClientInfoResponse extends RCRespone {
        @JsonProperty
        public boolean DATA;
    }

    public static class OperationStatusResponse extends RCRespone {
        @JsonProperty
        public String DATA;
    }
}
