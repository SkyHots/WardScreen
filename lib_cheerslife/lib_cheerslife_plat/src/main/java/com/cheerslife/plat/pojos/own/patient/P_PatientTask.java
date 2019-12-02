package com.cheerslife.plat.pojos.own.patient;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2019/11/29
 *     desc   :
 * </pre>
 */
public class P_PatientTask implements RealmModel, Initialization, IJsonPojo, Serializable, Cloneable{


    @JsonProperty
    private int JobType;
    @JsonProperty
    private String BedNo;
    @JsonProperty
    private String JobName;
    @JsonProperty
    private String JobDetail;
    @JsonProperty
    private int StartJobDateTime;
    @JsonProperty
    private String FontIcon;
    @JsonProperty
    private String Color;
    @JsonProperty
    private Object NursingPractice;
    @JsonProperty
    private String VoiceUrl;
    @JsonProperty
    private int VoiceTimeSeconds;
    @JsonProperty
    private String QRCodeUrl;
    @JsonProperty
    private String QRCodeTitle;
    @JsonProperty
    private String OfficeID;

    private boolean IsDeleted;

    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    public int getUUID() {
        return UUID;
    }

    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        if (params != null) {
            OfficeID = (String) params[0];
        }
        UUID = (BedNo + StartJobDateTime + OfficeID).hashCode();
        if (IsDeleted)
            isNew = false;
    }

    public int getJobType() { return JobType;}

    public void setJobType(int JobType) { this.JobType = JobType;}

    public String getBedNo() { return BedNo;}

    public void setBedNo(String BedNo) { this.BedNo = BedNo;}

    public String getJobName() { return JobName;}

    public void setJobName(String JobName) { this.JobName = JobName;}

    public String getJobDetail() { return JobDetail;}

    public void setJobDetail(String JobDetail) { this.JobDetail = JobDetail;}

    public int getStartJobDateTime() { return StartJobDateTime;}

    public void setStartJobDateTime(int StartJobDateTime) { this.StartJobDateTime = StartJobDateTime;}

    public String getFontIcon() { return FontIcon;}

    public void setFontIcon(String FontIcon) { this.FontIcon = FontIcon;}

    public String getColor() { return Color;}

    public void setColor(String Color) { this.Color = Color;}

    public Object getNursingPractice() { return NursingPractice;}

    public void setNursingPractice(Object NursingPractice) { this.NursingPractice = NursingPractice;}

    public String getVoiceUrl() { return VoiceUrl;}

    public void setVoiceUrl(String VoiceUrl) { this.VoiceUrl = VoiceUrl;}

    public int getVoiceTimeSeconds() { return VoiceTimeSeconds;}

    public void setVoiceTimeSeconds(int VoiceTimeSeconds) { this.VoiceTimeSeconds = VoiceTimeSeconds;}

    public String getQRCodeUrl() { return QRCodeUrl;}

    public void setQRCodeUrl(String QRCodeUrl) { this.QRCodeUrl = QRCodeUrl;}

    public String getQRCodeTitle() { return QRCodeTitle;}

    public void setQRCodeTitle(String QRCodeTitle) { this.QRCodeTitle = QRCodeTitle;}

}
