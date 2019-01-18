package com.cheerslife.plat.pojos.own.patient;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/12/17
 * des:医嘱信息表
 */
public class P_Advice implements Initialization, IJsonPojo, Serializable {
    boolean isNew = true;

    public boolean isNew() {
        return isNew;
    }

    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        if (IsDeleted)
            isNew = false;
    }

    @JsonProperty
    private String InHosID;//住院号

    @JsonProperty
    private short InHosTimes;//住院次数

    @JsonProperty
    private String OfficeID;//科室ID

    @JsonProperty
    private String DoctorAdviceNO;//医嘱号

    @JsonProperty
    private String SubDoctorAdviceNO;//

    @JsonProperty
    private String DoctorAdviceType;//医嘱类型

    @JsonProperty
    private String DoctorAdviceClassification;//

    @JsonProperty
    private Date StartDateTime;//开始时间

    @JsonProperty
    private String DoctorAdviceContent;//

    @JsonProperty
    private String Frequency;//频率

    @JsonProperty
    private String MedicationMethod;//用药方式

    @JsonProperty
    private String Dosage;//剂量

    @JsonProperty
    private String DosageUnit;//剂量单位

    @JsonProperty
    private Date StopDateTime;//停止时间

    @JsonProperty
    private String Doctor;//医生

    @JsonProperty
    private short ExecuteTimes;//执行次数

    @JsonProperty
    private String DosageType;//医嘱用量类型

    @JsonProperty
    private Date ConfirmDateTime;//确认时间

    @JsonProperty
    private String Note;//

    @JsonProperty
    private String ExecuteTimeDesc;//执行次数

    @JsonProperty
    private Date LastExecutedTime;

    @JsonProperty
    private short DoctorAdviceStatus;//

    @JsonProperty
    private Date LastModifiedTime;//

    @JsonProperty
    private String TotalDescription;//

    @JsonProperty
    private String Remark;//

    @JsonProperty
    private short UnitPrice;//

    @JsonProperty
    private short IsImport;//

    @JsonProperty
    private String CreateTime;//

    @JsonProperty
    private String CreatedBy;//

    @JsonProperty
    private String ModifyTime;//

    @JsonProperty
    private String ModifiedBy;//

    @JsonProperty
    private boolean IsDeleted;//


    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getDoctorAdviceNO() {
        return DoctorAdviceNO;
    }

    public String getSubDoctorAdviceNO() {
        return SubDoctorAdviceNO;
    }

    public String getDoctorAdviceType() {
        return DoctorAdviceType != null ? DoctorAdviceType : " ";
    }

    public String getDoctorAdviceClassification() {
        return DoctorAdviceClassification;
    }

    public Date getStartDateTime() {
        return StartDateTime;
    }

    public String getDoctorAdviceContent() {
        return DoctorAdviceContent != null ? DoctorAdviceContent : " ";
    }

    public String getFrequency() {
        return Frequency != null ? Frequency : "";
    }

    public String getMedicationMethod() {
        return MedicationMethod != null ? MedicationMethod : "";
    }

    public String getDosage() {
        return Dosage != null ? Dosage : " ";
    }

    public String getDosageUnit() {
        return DosageUnit != null ? DosageUnit : "";
    }

    public Date getStopDateTime() {
        return StopDateTime;
    }

    public String getDoctor() {
        return Doctor;
    }

    public short getExecuteTimes() {
        return ExecuteTimes;
    }

    public String getDosageType() {
        return DosageType != null ? DosageType : " ";
    }

    public Date getConfirmDateTime() {
        return ConfirmDateTime;
    }

    public String getNote() {
        return Note != null ? Note : "";
    }

    public String getExecuteTimeDesc() {
        return ExecuteTimeDesc;
    }

    public Date getLastExecutedTime() {
        return LastExecutedTime;
    }

    public short getDoctorAdviceStatus() {
        return DoctorAdviceStatus;
    }

    public Date getLastModifiedTime() {
        return LastModifiedTime;
    }

    public String getTotalDescription() {
        return TotalDescription;
    }

    public String getRemark() {
        return Remark;
    }

    public short getUnitPrice() {
        return UnitPrice;
    }

    public short getIsImport() {
        return IsImport;
    }

    public String getCreateTime() {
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

    public boolean isDeleted() {
        return IsDeleted;
    }
}
