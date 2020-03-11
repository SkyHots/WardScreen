package com.cheerslife.plat.pojos.own.door;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
public class P_DoorIntro implements Serializable {


    @JsonProperty
    private int DisplayType;
    @JsonProperty
    private String Url;

    public int getDisplayType() {
        return DisplayType;
    }

    public String getUrl() {
        return Url;
    }

    @Override
    public String toString() {
        return "P_DoorIntro{" +
                ", DisplayType=" + DisplayType +
                ", Url='" + Url + '\'' +
                '}';
    }
}
