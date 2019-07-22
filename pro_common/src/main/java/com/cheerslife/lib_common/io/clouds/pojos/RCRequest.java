package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class RCRequest {
    @JsonProperty
    public String officeID;

    public RCRequest(String officeID) {
        this.officeID = officeID;
    }

    public static class ConfigRequest extends RCRequest {
        @JsonProperty
        public String ScreenCode;

        public ConfigRequest(String ScreenCode) {
            super("");
            this.ScreenCode = ScreenCode;
        }
    }

    public static class NurseGroupRequest extends RCRequest {
        @JsonProperty
        public String currentDate;

        public NurseGroupRequest(String officeID, String currentDate) {
            super(officeID);
            this.currentDate = currentDate;
        }
    }


    public static class NurseThreePlanRequest extends RCRequest {
        @JsonProperty
        public String userid;
        @JsonProperty
        public Date startTime;
        @JsonProperty
        public Date endTime;

        public NurseThreePlanRequest(String officeID, String userid, Date startTime, Date endTime) {
            super(officeID);
            this.userid = userid;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    public static class NoteRequest extends RCRequest {
        @JsonProperty
        public String time;

        public NoteRequest(String officeID, String time) {
            super(officeID);
            this.time = time;
        }
    }

    public static class BedExchangeRequest extends RCRequest {
        @JsonProperty
        public String TranID;
        @JsonProperty
        private String InHosID;
        @JsonProperty
        private short InHosTimes;
        @JsonProperty
        private String OldBedID;
        @JsonProperty
        private String NewBedID;
        @JsonProperty
        private short TranStatus;
        @JsonProperty
        private String Commentary;
        @JsonProperty
        private String PatientName;
        @JsonProperty
        private String ToOfficeID;
        @JsonProperty
        private String FormOfficeID;
        @JsonProperty
        private String TranDate;

        public BedExchangeRequest(String oldId, String newId, String inHosId
                , short InHosTimes, String PatientName) {
            super(Plat.OFFICEID);
            this.OldBedID = oldId;
            this.NewBedID = newId;
            this.InHosID = inHosId;
            this.InHosTimes = InHosTimes;

            this.TranDate = TimeUtils.SDF_DEFAULT.format(new Date(TimeUtils.getNowTime()));
            this.Commentary = "手动转床";
            this.PatientName = PatientName;
            this.ToOfficeID = Plat.OFFICEID;
            this.FormOfficeID = Plat.OFFICEID;

        }

        public BedExchangeRequest(String oldId, String newId) {
            super(Plat.OFFICEID);
            this.OldBedID = oldId;
            this.NewBedID = newId;
            this.TranDate = TimeUtils.SDF_DEFAULT.format(new Date(TimeUtils.getNowTime()));
            this.Commentary = "手动转床";
            this.ToOfficeID = Plat.OFFICEID;
            this.FormOfficeID = Plat.OFFICEID;

        }

        public BedExchangeRequest(String TranID) {
            super(Plat.OFFICEID);
            this.TranID = TranID;
            this.InHosID = Plat.OFFICEID;
        }

        public void setDate(P_BedExchange exchange) {
            TranID = exchange.getTranID();
            InHosID = exchange.getInHosID();
            InHosTimes = exchange.getInHosTimes();
            TranStatus = exchange.getTranStatus();
            Commentary = exchange.getCommentary();
            PatientName = exchange.getPatientName();
            ToOfficeID = exchange.getToOfficeID();
            FormOfficeID = exchange.getFormOfficeID();
        }

    }

    public static class P_NoteRequest extends RCRequest {
        public P_Note pNote;

        public P_NoteRequest(P_Note note) {
            super(Plat.OFFICEID);
            this.pNote = note;
        }
    }

    public static class NurseRemindData extends RCRequest {

        public P_RemindData remindData = new P_RemindData();

        public NurseRemindData() {
            super(Plat.OFFICEID);
        }
    }

    public static class PatientStatusData extends RCRequest {
        @JsonProperty
        private String InHosID;
        @JsonProperty
        private short InHosTimes;
        @JsonProperty
        private short Status;

        public PatientStatusData(String inHosID, short inHosTimes, short status) {
            super(Plat.OFFICEID);
            InHosID = inHosID;
            InHosTimes = inHosTimes;
            Status = status;
        }
    }
}
