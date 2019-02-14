package com.cheerslife.plat.pojos.own.other;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/2/13
 * des:
 */
@RealmClass
public class P_Receipt implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String ReceiptID;
    @JsonProperty
    private String OfficeID;
    @JsonProperty
    private String BedID;
    @JsonProperty
    private String LendName;
    @JsonProperty
    private Date LendDate;
    @JsonProperty
    private Date ReturnDate;
    @JsonProperty
    private short ReturnStatus;
    @JsonProperty
    private String ReceiveName;
    @JsonProperty
    private String ReceiveState;
    @JsonProperty
    private String LendType;
    @JsonProperty
    private Date CreateTime;
    @JsonProperty
    private String CreatedBy;
    @JsonProperty
    private String ModifyTime;
    @JsonProperty
    private String ModifiedBy;

    public String getReceiptID() {
        return ReceiptID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getBedID() {
        return BedID != null ? BedID : "";
    }

    public String getLendName() {
        return LendName != null ? LendName : "";
    }

    public Date getLendDate() {
        return LendDate;
    }

    public Date getReturnDate() {
        return ReturnDate;
    }

    public short getReturnStatus() {
        return ReturnStatus;
    }

    public String getReceiveName() {
        return ReceiveName;
    }

    public String getReceiveState() {
        return ReceiveState;
    }

    public String getLendType() {
        return LendType;
    }

    public Date getCreateTime() {
        return CreateTime;
    }

    public String getCreatedBy() {
        return CreatedBy;
    }

    public String getModifyTime() {
        return ModifyTime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }

    public void setReceiptID(String receiptID) {
        ReceiptID = receiptID;
    }

    public void setOfficeID(String officeID) {
        OfficeID = officeID;
    }

    public void setBedID(String bedID) {
        BedID = bedID;
    }

    public void setLendName(String lendName) {
        LendName = lendName;
    }

    public void setLendDate(Date lendDate) {
        LendDate = lendDate;
    }

    public void setReturnDate(Date returnDate) {
        ReturnDate = returnDate;
    }

    public void setReturnStatus(short returnStatus) {
        ReturnStatus = returnStatus;
    }

    public void setReceiveName(String receiveName) {
        ReceiveName = receiveName;
    }

    public void setReceiveState(String receiveState) {
        ReceiveState = receiveState;
    }

    public void setLendType(String lendType) {
        LendType = lendType;
    }

    public void setCreateTime(Date createTime) {
        CreateTime = createTime;
    }

    public void setCreatedBy(String createdBy) {
        CreatedBy = createdBy;
    }

    public void setModifyTime(String modifyTime) {
        ModifyTime = modifyTime;
    }

    public void setModifiedBy(String modifiedBy) {
        ModifiedBy = modifiedBy;
    }
}
