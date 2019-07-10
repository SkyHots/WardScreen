package com.cheerslife.plat.pojos.own.patient;

import android.content.Context;
import android.support.annotation.MainThread;
import android.util.Log;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.nurse.P_NurseDocRelationBed;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;
import io.realm.annotations.Required;

/**
 * Author:rent
 * date:2018/11/28
 * des:
 */
@RealmClass
public class P_Patient implements IRealmData, Serializable, Comparable<P_Patient>, Cloneable {
    @PrimaryKey
    private int UUID;
    private String OFFWARD;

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
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(InHosID + InHosTimes + OfficeID).hashCode();
        if (!isDeleted()) {
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
        }

    }

    @JsonProperty
    private String InHosID;//住院号
    @JsonProperty
    private short InHosTimes;//住院次数
    @JsonProperty
    private String BedNO;//床号
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String PatientName;//姓名
    @JsonProperty
    private String Gender;//性别
    @JsonProperty
    private Date Birthday;//出生日期
    @JsonProperty
    private String Nation;//民族
    @JsonProperty
    private String NurseLevel;//护理级别
    @JsonProperty
    private String Diagnosis;//诊断
    @JsonProperty
    private Date InHosDate;//入科时间
    @JsonProperty
    private String Doctor;//主治医生
    @JsonProperty
    private String Description;//描述
    @JsonProperty
    private Date OperateTime;//操作时间
    @JsonProperty
    private String Nurse;//责任护士
    @JsonProperty
    private String LeaveHospitalState;//出院状态
    @JsonProperty
    private String PatientCondition;//病情
    @JsonProperty
    private String PatientFileNO;//病人编号
    @JsonProperty
    private Date OutHosDate;//出院时间
    @JsonProperty
    private short InHosState;//在院状态
    @JsonProperty
    private String LastBedNo;//最终床号
    @JsonProperty
    private Date EnterHospitalDate;//入院时间
    @JsonProperty
    private String PatientState;//病人状态
    @JsonProperty
    private String Age;//年龄
    @JsonProperty
    private Date DoctorAdviceOutHosDate;//医嘱出院时间

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getBedNO() {
        return BedNO != null ? BedNO : " ";
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getPatientName() {
        return PatientName;
    }

    public String getGender() {
        return Gender != null ? Gender : "";
    }

    public Date getBirthday() {
        return Birthday;
    }

    public String getNation() {
        return Nation != null ? Nation : "";
    }

    public String getNurseLevel() {
        if (StringUtils.isBlank(NurseLevel))
            return "";
        return NurseLevel;
    }

    public String getAge() {
        if (Age.isEmpty())
            return "";
        else
            return Age;
    }

    public String getDiagnosis() {
        return Diagnosis != null ? Diagnosis : " ";
    }

    public Date getInHosDate() {
        return InHosDate;
    }

    public String getDoctor() {
        return Doctor != null ? Doctor : " ";
    }

    @MainThread
    public String getDoctorName() {
        P_Doctor doctor = Plat.getRealm().where(P_Doctor.class).equalTo("DoctorID", Doctor)
                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
        if (doctor != null)
            return doctor.getName();
        return "";
    }

    public String getDescription() {
        return Description;
    }

    public Date getOperateTime() {
        return OperateTime;
    }

    @MainThread
    public String getHisBedNo() {
        P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", getBedNO()).equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew", true).findFirst();
        if (bed != null)
            return bed.getHISBedNo();
        return "";
    }

    @MainThread
    public List<P_Nurse> getNurse() {
        RealmResults<P_NurseDocRelationBed> docRelationBeds = Plat.getRealm().where(P_NurseDocRelationBed.class).equalTo("HISBedNo", getHisBedNo())
                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAll();
        List<P_Nurse> nurseList = Lists.newLinkedList();
        if (docRelationBeds != null) {
            for (P_NurseDocRelationBed relationBed : docRelationBeds) {
                P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", relationBed.getUserID()).equalTo("OfficeID", Plat.OFFICEID)
                        .equalTo("isNew", true).findFirst();
                if (nurse != null)
                    nurseList.add(nurse);
            }
        }
        return nurseList;
    }

    public String getLeaveHospitalState() {
        return LeaveHospitalState;
    }

    public String getPatientCondition() {
        return PatientCondition != null ? PatientCondition : "";
    }

    public String getPatientFileNO() {
        return PatientFileNO;
    }

    public Date getOutHosDate() {
        return OutHosDate;
    }

    public short getInHosState() {
        return InHosState;
    }

    public String getLastBedNo() {
        return LastBedNo;
    }

    public void setBedNO(String bedNO) {
        BedNO = bedNO;
    }

    public Date getEnterHospitalDate() {
        return EnterHospitalDate != null ? EnterHospitalDate : null;
    }

    public String getPatientState() {
        return PatientState;
    }

    public Date getDoctorAdviceOutHosDate() {
        return DoctorAdviceOutHosDate;
    }

    @JsonProperty
    private short DisplayOrder;//显示顺序
    @JsonProperty
    private String CreatedBy;//建人
    @JsonProperty
    private Date Createtime;//创建时间
    @JsonProperty
    private String ModifiedBy;//修改人
    @JsonProperty
    private Date ModifyTime;//修改时间2
    @JsonProperty
    private boolean IsDeleted;//是否删除

    public short getDisplayOrder() {
        return DisplayOrder;
    }

    public String getCreatedBy() {
        return CreatedBy;
    }

    public Date getCreatetime() {
        return Createtime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }

    public Date getModifyTime() {
        return ModifyTime;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }


    private P_PatientCost patientCost;

    public P_PatientCost getPatientCost() {
        return patientCost;
    }

    public void setPatientCost(P_PatientCost patientCost) {
        this.patientCost = patientCost;
    }

    @Override
    public int compareTo(P_Patient o) {
        if (DisplayOrder > o.DisplayOrder)
            return 1;
        else
            return -1;
    }

    /**
     * 获取护理颜色
     */
    public String getLevelColor() {
        P_ColorConfig colorConfig = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level", getNurseLevel()).findFirst();
        if (colorConfig != null)
            return colorConfig.getFirstColor();
        return "#FF5A6AC1";
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
