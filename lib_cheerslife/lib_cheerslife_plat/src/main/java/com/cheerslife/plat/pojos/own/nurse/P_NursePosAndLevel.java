package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/1/14
 * des:
 */
@RealmClass
public class P_NursePosAndLevel implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DictionaryID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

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
