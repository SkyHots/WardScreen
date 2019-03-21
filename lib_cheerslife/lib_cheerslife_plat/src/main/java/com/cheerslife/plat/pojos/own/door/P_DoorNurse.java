package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.RealmResults;
import io.realm.annotations.LinkingObjects;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
@RealmClass
public class P_DoorNurse implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        if (MedicalInfoID == null)
            UUID = this.hashCode();
        else {
            UUID = String.valueOf(MedicalInfoID).hashCode();
        }
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String MedicalInfoID;
    @JsonProperty
    private String MedicalName;
    @JsonProperty
    private String WorkPhotoUrl;
    @JsonProperty
    private String Position;
    @JsonProperty
    private String CardUrl;

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }

    public String getMedicalInfoID() {
        return MedicalInfoID;
    }

    public void setMedicalInfoID(String medicalInfoID) {
        MedicalInfoID = medicalInfoID;
    }

    public String getMedicalName() {
        return MedicalName != null ? MedicalName : "";
    }

    public void setMedicalName(String medicalName) {
        MedicalName = medicalName;
    }

    public String getWorkPhotoUrl() {
        return WorkPhotoUrl;
    }

    public void setWorkPhotoUrl(String workPhotoUrl) {
        WorkPhotoUrl = workPhotoUrl;
    }

    public String getPosition() {
        return Position;
    }

    public void setPosition(String position) {
        Position = position;
    }

    public String getCardUrl() {
        return CardUrl;
    }

    public void setCardUrl(String cardUrl) {
        CardUrl = cardUrl;
    }
}
