package com.cheerslife.lib_common.io.clouds.pojos.mq;

import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

public class RegistResponse
        implements Serializable, IJsonPojo {
    @JsonProperty
    public String DormancyConfig;
    @JsonProperty
    public String MqCallControlRoutingKey;
    @JsonProperty
    public MqConfigEntity MqConfig;
    @JsonProperty
    public String MqHeartBeatRoutingKey;
    @JsonProperty
    public List<String> MqRoutingKeyArray;
    @JsonProperty
    public String OfficeID;
    @JsonProperty
    public String OfficeName;
    @JsonProperty
    public String ScreenID;
    @JsonProperty
    public String ScreenType;
    @JsonProperty
    public String WardID;
    @JsonProperty
    public String WardName;

//    public RegistResponse() {
//        DormancyConfig = "23:30-06:40";
//        MqCallControlRoutingKey = "CallControl.O000000004.W000000001.005";
//
//
//        MqHeartBeatRoutingKey="HeartBeat.O000000004.W000000001.005";
//    }


    @Override
    public String toString() {
        return "RegistResponse{" +
                "DormancyConfig='" + DormancyConfig + '\'' +
                ", MqCallControlRoutingKey='" + MqCallControlRoutingKey + '\'' +
                ", MqConfig=" + MqConfig.toString() +
                ", MqHeartBeatRoutingKey='" + MqHeartBeatRoutingKey + '\'' +
                ", MqRoutingKeyArray=" + MqRoutingKeyArray +
                ", OfficeID='" + OfficeID + '\'' +
                ", OfficeName='" + OfficeName + '\'' +
                ", ScreenID='" + ScreenID + '\'' +
                ", ScreenType='" + ScreenType + '\'' +
                ", WardID='" + WardID + '\'' +
                ", WardName='" + WardName + '\'' +
                '}';
    }
}