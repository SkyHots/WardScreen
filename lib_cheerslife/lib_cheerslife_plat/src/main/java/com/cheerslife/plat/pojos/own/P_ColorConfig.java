package com.cheerslife.plat.pojos.own;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/29
 * des:
 */

public class P_ColorConfig implements Serializable {
    public String getUUID() {
        return UUID;
    }

    private String UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private String Level;

    @JsonProperty
    private String FirstColor;
    @JsonProperty
    private String SecondColor;

    public String getLevel() {
        return Level;
    }

    public String getFirstColor() {
        return FirstColor;
    }

    public String getSecondColor() {
        return SecondColor;
    }
    @JsonProperty
    private boolean IsDeleted;
}
