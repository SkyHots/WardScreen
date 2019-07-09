package com.cheerslife.lib_common.io.clouds.pojos.mq;

import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public class MqConfigEntity
        implements Serializable, IJsonPojo {
    @JsonProperty
    public String Exchange;
    @JsonProperty
    public String IP;
    @JsonProperty
    public String Password;
    @JsonProperty
    public int Port;
    @JsonProperty
    public String UserName;
    @JsonProperty
    public String type;

//    public MqConfigEntity(){
//        Exchange="SmartScreenBus";
//        IP="192.168.2.250";
//    }


    @Override
    public String toString() {
        return "MqConfigEntity{" +
                "Exchange='" + Exchange + '\'' +
                ", IP='" + IP + '\'' +
                ", Password='" + Password + '\'' +
                ", Port=" + Port +
                ", UserName='" + UserName + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}