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

    public static class PostWifiBean extends RCRequest {


        /**
         * RECORD_ID : string
         * OFFICE_ID : string
         * WARD_ID : string
         * HIS_BED_NO : string
         * DEVICE_TYPE : string
         * DEVICE_ID : string
         * LOG_TYPE : string  (NET,..)
         * LOG_LEVEL : string  (INFO,DEBUG,WARN,ERROR)
         * LOG_MESSAGE : string
         * RECORD_TIME : 2020-01-08T01:50:33.239Z
         */

        @JsonProperty
        public String OFFICE_ID;
        @JsonProperty
        public String WARD_ID;
        @JsonProperty
        public String HIS_BED_NO;
        @JsonProperty
        public String DEVICE_TYPE;
        @JsonProperty
        public String DEVICE_ID;
        @JsonProperty
        public String LOG_TYPE;
        @JsonProperty
        public String LOG_LEVEL;
        @JsonProperty
        public String LOG_MESSAGE;
        @JsonProperty
        public String RECORD_TIME;

        /**
         *
         * @param OFFICE_ID
         * @param WARD_ID
         * @param HIS_BED_NO
         * @param DEVICE_TYPE
         * @param DEVICE_ID
         * @param LOG_TYPE
         * @param LOG_LEVEL
         * @param LOG_MESSAGE
         * @param RECORD_TIME
         */
        public PostWifiBean( String OFFICE_ID, String WARD_ID, String HIS_BED_NO, String DEVICE_TYPE,
                             String DEVICE_ID, String LOG_TYPE, String LOG_LEVEL, String LOG_MESSAGE, String RECORD_TIME) {
            super(Plat.OFFICEID);
            this.OFFICE_ID = OFFICE_ID;
            this.WARD_ID = WARD_ID;
            this.HIS_BED_NO = HIS_BED_NO;
            this.DEVICE_TYPE = DEVICE_TYPE;
            this.DEVICE_ID = DEVICE_ID;
            this.LOG_TYPE = LOG_TYPE;
            this.LOG_LEVEL = LOG_LEVEL;
            this.LOG_MESSAGE = LOG_MESSAGE;
            this.RECORD_TIME = RECORD_TIME;
        }

        /**
         *
         * @param OFFICE_ID
         * @param WARD_ID
         * @param DEVICE_TYPE
         * @param DEVICE_ID
         * @param LOG_TYPE
         * @param LOG_LEVEL
         * @param LOG_MESSAGE
         * @param RECORD_TIME
         */
        public PostWifiBean( String OFFICE_ID, String WARD_ID, String DEVICE_TYPE, String DEVICE_ID,
                             String LOG_TYPE, String LOG_LEVEL, String LOG_MESSAGE, String RECORD_TIME) {
            super(Plat.OFFICEID);
            this.OFFICE_ID = OFFICE_ID;
            this.WARD_ID = WARD_ID;
            this.DEVICE_TYPE = DEVICE_TYPE;
            this.DEVICE_ID = DEVICE_ID;
            this.LOG_TYPE = LOG_TYPE;
            this.LOG_LEVEL = LOG_LEVEL;
            this.LOG_MESSAGE = LOG_MESSAGE;
            this.RECORD_TIME = RECORD_TIME;
        }

        public PostWifiBean(String OFFICE_ID, String DEVICE_TYPE, String DEVICE_ID, String LOG_TYPE, String LOG_LEVEL,
                            String LOG_MESSAGE, String RECORD_TIME) {
            super(Plat.OFFICEID);
            this.OFFICE_ID = OFFICE_ID;
            this.DEVICE_TYPE = DEVICE_TYPE;
            this.DEVICE_ID = DEVICE_ID;
            this.LOG_TYPE = LOG_TYPE;
            this.LOG_LEVEL = LOG_LEVEL;
            this.LOG_MESSAGE = LOG_MESSAGE;
            this.RECORD_TIME = RECORD_TIME;
        }

        @Override
        public String toString() {
            return "PostWifiBean{" +
                    "OFFICE_ID='" + OFFICE_ID + '\'' +
                    ", WARD_ID='" + WARD_ID + '\'' +
                    ", HIS_BED_NO='" + HIS_BED_NO + '\'' +
                    ", DEVICE_TYPE='" + DEVICE_TYPE + '\'' +
                    ", DEVICE_ID='" + DEVICE_ID + '\'' +
                    ", LOG_TYPE='" + LOG_TYPE + '\'' +
                    ", LOG_LEVEL='" + LOG_LEVEL + '\'' +
                    ", LOG_MESSAGE='" + LOG_MESSAGE + '\'' +
                    ", RECORD_TIME='" + RECORD_TIME + '\'' +
                    '}';
        }
    }
}
