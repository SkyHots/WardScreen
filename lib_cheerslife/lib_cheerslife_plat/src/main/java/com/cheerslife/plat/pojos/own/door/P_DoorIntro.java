package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/21
 * des:
 */
@RealmClass
public class P_DoorIntro implements IRealmData, Serializable {
    @PrimaryKey
    private int UUID;
    private String OFFWARD;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(DisplayType).hashCode();
        if (!IsDeleted)
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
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

    @Override
    public int getUUID() {
        return UUID;
    }

    @Override
    public RealmList getRealmList() {
        return null;
    }

    @Override
    public List getSubItems() {
        return null;
    }

    @Override
    public String toString() {
        return "P_DoorIntro{" +
                "UUID=" + UUID +
                ", OFFWARD='" + OFFWARD + '\'' +
                ", IsDeleted=" + IsDeleted +
                ", DisplayType=" + DisplayType +
                ", Url='" + Url + '\'' +
                '}';
    }
}
