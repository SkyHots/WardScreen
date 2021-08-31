package com.cheerslife.lib_common.io.clouds.pojos;

import android.text.TextUtils;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
        public String OFFICE_NAME;
        @JsonProperty
        public String WARD_NAME;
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
        public PostWifiBean(String OFFICE_ID, String WARD_ID, String HIS_BED_NO, String DEVICE_TYPE,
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
         * @param OFFICE_ID
         * @param WARD_ID
         * @param DEVICE_TYPE
         * @param DEVICE_ID
         * @param LOG_TYPE
         * @param LOG_LEVEL
         * @param LOG_MESSAGE
         * @param RECORD_TIME
         */
        public PostWifiBean(String OFFICE_ID, String WARD_ID, String DEVICE_TYPE, String DEVICE_ID,
                            String LOG_TYPE, String LOG_LEVEL, String LOG_MESSAGE, String RECORD_TIME) {
            super(Plat.OFFICEID);
            this.OFFICE_ID = OFFICE_ID;
            this.OFFICE_NAME = Plat.OFFICENAME;
            this.WARD_ID = WARD_ID;
            this.WARD_NAME = Plat.WARDNAME;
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
            this.OFFICE_NAME = Plat.OFFICENAME;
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ScreenConfig extends RCRequest {

        public ScreenConfig() {
            super(Plat.OFFICEID);
        }

        // 客户端ID
        @JsonProperty
        public String DEVICE_ID;
        // 客户端MAC地址
        @JsonProperty
        public String MAC;
        // 程序类型
        @JsonProperty
        public String PROGRAM_TYPE;
        // 程序版本号
        @JsonProperty
        public String VERSION;
        // 科室号
        @JsonProperty
        public String OFFICE_ID;
        @JsonProperty
        public String OFFICE_NAME;
        // 病房ID
        @JsonProperty
        public String WARD_ID;
        @JsonProperty
        public String WARD_NAME;
        // 科床号
        @JsonProperty
        public String BED_NO;
        // 客户端状态-0-离线；1-在线
        @JsonProperty
        public int STATE;
        // 客户端IP地址
        @JsonProperty
        public String CLIENT_IP;
        // 客户端本地配置服务端IP
        @JsonProperty
        public String SERVER_IP;
        // 客户端本地配置服务端口号
        @JsonProperty
        public String SERVER_PORT;
        // 最后一次配置修改来源 0-客户端  1-后台
        @JsonProperty
        public int MODIFY_SOURCE;
        // 最后一次健康监测时间
        @JsonProperty
        public String LAST_CHECK_TIME;
        // 上一次重启时间
        @JsonProperty
        public String LAST_RESTART_TIME;

        public void setDEVICE_ID(String DEVICE_ID) {
            this.DEVICE_ID = DEVICE_ID;
        }

        public void setMAC(String MAC) {
            this.MAC = MAC;
        }

        public void setPROGRAM_TYPE(String PROGRAM_TYPE) {
            this.PROGRAM_TYPE = PROGRAM_TYPE;
        }

        public void setVERSION(String VERSION) {
            this.VERSION = VERSION;
        }

        public void setOFFICE_ID(String OFFICE_ID) {
            this.OFFICE_ID = OFFICE_ID;
        }

        public void setOFFICE_NAME(String OFFICE_NAME) {
            this.OFFICE_NAME = OFFICE_NAME;
        }

        public void setWARD_ID(String WARD_ID) {
            this.WARD_ID = WARD_ID;
        }

        public void setWARD_NAME(String WARD_NAME) {
            this.WARD_NAME = WARD_NAME;
        }

        public void setBED_NO(String BED_NO) {
            this.BED_NO = BED_NO;
        }

        public void setSTATE(int STATE) {
            this.STATE = STATE;
        }

        public void setCLIENT_IP(String CLIENT_IP) {
            this.CLIENT_IP = CLIENT_IP;
        }

        public void setSERVER_IP(String SERVER_IP) {
            this.SERVER_IP = SERVER_IP;
        }

        public void setSERVER_PORT(String SERVER_PORT) {
            this.SERVER_PORT = SERVER_PORT;
        }

        public void setMODIFY_SOURCE(int MODIFY_SOURCE) {
            this.MODIFY_SOURCE = MODIFY_SOURCE;
        }

        public void setLAST_CHECK_TIME(String LAST_CHECK_TIME) {
            this.LAST_CHECK_TIME = LAST_CHECK_TIME;
        }

        public void setLAST_RESTART_TIME(String LAST_RESTART_TIME) {
            this.LAST_RESTART_TIME = LAST_RESTART_TIME;
        }

        public boolean isBedConfigRight() {
            return !TextUtils.isEmpty(OFFICE_ID) && !TextUtils.isEmpty(SERVER_IP)
                    && !TextUtils.isEmpty(SERVER_PORT) && !TextUtils.isEmpty(WARD_ID) && !TextUtils.isEmpty(BED_NO) && !TextUtils.isEmpty(MAC)
                    && !TextUtils.isEmpty(DEVICE_ID);
        }

        public boolean isDoorConfigRight() {
            return !TextUtils.isEmpty(OFFICE_ID) && !TextUtils.isEmpty(SERVER_IP) && !TextUtils.isEmpty(SERVER_PORT)
                    && !TextUtils.isEmpty(WARD_ID) && !TextUtils.isEmpty(MAC) && !TextUtils.isEmpty(DEVICE_ID);
        }

    }

}
