package com.cheerslife.lib_common.io.clouds.pojos;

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

//    @JsonProperty
//    private String Token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJMaWZlU2NyZWVuX0FkbWluXzAyNTciLCJqdGkiOiI0MDY3MDVkOC0wNzAyLTQ2OGItOGFkNS03MDhkMzhjY2Q5N2MiLCJpYXQiOjE1MzQ4NDUwNjIsIm5iZiI6MTUzNDg0MTQ2MiwiZXhwIjoxNTM0ODQ1MDYyLCJpc3MiOiJDaGVlcnNMaWZlIiwiYXVkIjoiTGlmZVNjcmVlbiJ9.JeB3BkHI5woDMQcO3mt-Av988sZKkICnHDaXhxPfMH4";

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

    public static class NoteRequest extends RCRequest{
        @JsonProperty
        public String time;

        public NoteRequest(String officeID, String time) {
            super(officeID);
            this.time = time;
        }
    }

}
