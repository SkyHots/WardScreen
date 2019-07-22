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
 * date:2019/7/18
 * des:
 */
@RealmClass
public class P_PatientStat implements IRealmData, Serializable, Cloneable {

    @PrimaryKey
    private int UUID;
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String InHosID;
    @JsonProperty
    private short InHosTimes;
    @JsonProperty
    private short Status;
    @JsonProperty
    private boolean IsDeleted;
    private String OFFWARD;

    @Override
    public void init(Context cx, Object... params) {
        UUID = (OfficeID + InHosID + InHosTimes + Status).hashCode();
        if (!IsDeleted)
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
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


    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public short getStatus() {
        return Status;
    }

    public void setStatus(short status) {
        Status = status;
    }
}
