package com.cheerslife.plat.pojos.own.patient;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;
import java.util.Date;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人-医嘱建议
 */
@RealmClass
public class P_PatientDocAdvice implements RealmModel, Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID + InHosTimes + OfficeID + DoctorAdviceNO + SubDoctorAdviceNO + DoctorAdviceType).hashCode();
    }

    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private String DoctorAdviceNO;//主医嘱编号
    private String SubDoctorAdviceNO;//子医嘱编号
    private String DoctorAdviceType;//医嘱类型
    private String LSC_OfficeID;//科室信_科室编号
    private String DoctorAdviceClassification;//医嘱分类
    private Date StartDateTime; //开始时间
    private String DoctorAdviceContent;//医嘱内容
    private String Frequency;//执行频率
    private String MedicationMethod;//用药方式
    private String Dosage;//一次剂量
    private String DosageUnit;//计量单位
    private Date StopDateTime;//停止时间
    private String Doctor;//开嘱医生
    private short ExecuteTimes;//执行次数
    private String DosageType;//剂型
    private Date ConfirmDateTime;//确认时间
    private String Note;//嘱托
    private String ExecuteTimeDesc;//执行时间描述
    private Date LastExecutedTime;//最后执行时间
    private short DoctorAdviceStatus;//医嘱状态
    private Date LastModifiedTime;//最后修改时间
    private String TotalDescription;//合并描述
    private String Remark;//备注
    private float UnitPrice;//单价
    private boolean IsImport;//是否特殊科室来源医嘱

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
        return DoctorAdviceType;
    }

    public String getDoctorAdviceClassification() {
        return DoctorAdviceClassification;
    }

    public Date getStartDateTime() {
        return StartDateTime;
    }

    public String getDoctorAdviceContent() {
        return DoctorAdviceContent;
    }

    public String getFrequency() {
        return Frequency;
    }

    public String getMedicationMethod() {
        return MedicationMethod;
    }

    public String getDosage() {
        return Dosage;
    }

    public String getDosageUnit() {
        return DosageUnit;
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
        return DosageType;
    }

    public Date getConfirmDateTime() {
        return ConfirmDateTime;
    }

    public String getNote() {
        return Note;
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

    public float getUnitPrice() {
        return UnitPrice;
    }

    public boolean isImport() {
        return IsImport;
    }
}
