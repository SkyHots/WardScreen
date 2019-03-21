package com.cheerslife.plat.pojos.own.door;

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
 * date:2019/3/21
 * des:
 */
@RealmClass
public class P_DoorIntro implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DisplayType).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;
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
}
