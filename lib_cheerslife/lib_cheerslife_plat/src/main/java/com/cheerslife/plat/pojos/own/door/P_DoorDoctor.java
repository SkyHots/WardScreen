package com.cheerslife.plat.pojos.own.door;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;


/**
 * Author:rent
 * date:2019/3/20
 * des:
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class P_DoorDoctor implements Serializable {

    private int UUID;
    private String OFFWARD;

    private String BedNO;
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
    @JsonProperty
    private boolean IsPartyMember;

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

    public boolean isPartyMember() {
        return IsPartyMember;
    }

    public void setPartyMember(boolean partyMember) {
        IsPartyMember = partyMember;
    }
}
