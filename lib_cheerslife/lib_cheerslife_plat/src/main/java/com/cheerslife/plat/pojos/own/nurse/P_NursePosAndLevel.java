package com.cheerslife.plat.pojos.own.nurse;

import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2019/1/14
 * des:
 */

public class P_NursePosAndLevel implements Serializable {

    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @JsonProperty
    private String DictionaryID;
    @JsonProperty
    private String Content;
    @JsonProperty
    private short Index;
    @JsonProperty
    private String ClassType;

    @JsonProperty
    private boolean IsDeleted;

    public String getDictionaryID() {
        return DictionaryID;
    }

    public String getContent() {
        return Content != null ? Content : "";
    }

    public short getIndex() {
        return Index;
    }

    public String getClassType() {
        return ClassType;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }
}
