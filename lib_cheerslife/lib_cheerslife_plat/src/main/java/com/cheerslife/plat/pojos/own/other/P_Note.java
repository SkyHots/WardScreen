package com.cheerslife.plat.pojos.own.other;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/8
 * des:
 */
@RealmClass
public class P_Note implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID = hashCode();

    @Override
    public void init(Context cx, Object... params) {

        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;

    @JsonProperty
    private String MemoID;

    @JsonProperty
    private String MemoType;

    @JsonProperty
    private String MemoContent;

    @JsonProperty
    private String OfficeID;

    @JsonProperty
    private short FontSize;

    @JsonProperty
    private Date StartTime;

    @JsonProperty
    private Date EndTime;


    public String getMemoID() {
        return MemoID != null ? MemoID : "";
    }

    public String getMemoType() {
        return MemoType;
    }

    public String getMemoContent() {
        return MemoContent;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public short getFontSize() {
        return FontSize;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public Date getEndTime() {
        return EndTime;
    }

    public void setOfficeID(String officeID) {
        OfficeID = officeID;
    }

    public void setMemoContent(String memoContent) {
        MemoContent = memoContent;
    }

    public void setMemoID(String memoID){
        MemoID=memoID;
    }

    public void setFontSize(short fontSize){
        FontSize=fontSize;
    }

    public void setMemoType(String memoType){
        MemoType=memoType;
    }

    public void setStartTime(Date startTime){
        StartTime=startTime;
    }
    public void setEndTime(Date endTime){
        EndTime=endTime;
    }
    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
