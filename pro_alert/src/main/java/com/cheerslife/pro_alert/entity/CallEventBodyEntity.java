package com.cheerslife.pro_alert.entity;

import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.pro_alert.CallHelpTypeCons;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Objects;

import static com.cheerslife.pro_alert.CallHelpTypeCons.ASK_FOR_HELP;
import static com.cheerslife.pro_alert.CallHelpTypeCons.CHANGE_INFUSION;
import static com.cheerslife.pro_alert.CallHelpTypeCons.NONE;
import static com.cheerslife.pro_alert.CallHelpTypeCons.QUESTION;
import static com.cheerslife.pro_alert.CallHelpTypeCons.UNCOMFORTABLE;

public class CallEventBodyEntity implements Serializable, IJsonPojo {
    @JsonProperty
    private int callHelpType;
    @JsonProperty
    private String wardID = "";
    @JsonProperty
    private String hisBedNo = "";
    @JsonProperty
    private String dn = "";
    @JsonProperty
    private String bedNo = "";
    @JsonProperty
    private String wardName = "";
    @JsonProperty
    private String officeID = "";

    private int no;
    private String remoteAddress;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CallEventBodyEntity that = (CallEventBodyEntity) o;
        return Objects.equals(wardID, that.wardID) &&
                Objects.equals(hisBedNo, that.hisBedNo) &&
                Objects.equals(bedNo, that.bedNo) &&
                Objects.equals(wardName, that.wardName);
    }

    @Override
    public int hashCode() {

        return Objects.hash(wardID, hisBedNo, bedNo, wardName);
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public CallHelpTypeCons getCallHelpType() {
        if (callHelpType == CHANGE_INFUSION.type()) {
            return CHANGE_INFUSION;
        } else if (callHelpType == UNCOMFORTABLE.type()) {
            return UNCOMFORTABLE;
        } else if (callHelpType == QUESTION.type()) {
            return QUESTION;
        } else if (callHelpType == ASK_FOR_HELP.type()) {
            return ASK_FOR_HELP;
        } else {
            return NONE;
        }
    }

    public void setCallHelpType(int callHelpType) {
        this.callHelpType = callHelpType;
    }

    public String getWardID() {
        return wardID != null ? wardID : "";
    }

    public void setWardID(String wardID) {
        this.wardID = wardID;
    }

    public String getHisBedNo() {
        return hisBedNo;
    }

    public void setHisBedNo(String hisBedNo) {
        this.hisBedNo = hisBedNo;
    }

    public String getDn() {
        return dn;
    }

    public void setDn(String dn) {
        this.dn = dn;
    }

    public int getNo() {
        return no;
    }

    public void setNo(int no) {
        this.no = no;
    }

    public String getRemoteAddress() {
        return remoteAddress;
    }

    public void setRemoteAddress(String remoteAddress) {
        this.remoteAddress = remoteAddress;
    }

    public String getOfficeID() {
        return officeID != null ? officeID : "";
    }

    public CallEventBodyEntity() {
        this.callHelpType = 1;
        this.wardID = "1";
        this.hisBedNo = "3";
        this.dn = "1";
        this.bedNo = "3";
        this.wardName = "1";
        this.officeID = "1";
        this.no = 1;
        this.remoteAddress = "1";
    }
}
