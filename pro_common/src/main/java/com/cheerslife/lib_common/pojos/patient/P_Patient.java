package com.cheerslife.lib_common.pojos.patient;

import com.cheerslife.lib_common.pojos.ComPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人信息表
 */
public class P_Patient extends ComPojo {
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String BedNO;//床号
    private String OfficeID;//科室编号
    private String PatientName;//姓名
    private String Gender;//性别
    private Date Birthday;//出生日期
    private String Nation;//民族
    private String NurseLevel;//护理级别
    private String Diagnosis;//诊断
    private Date InHosDate;//入科时间
    private String Doctor;//主治医生
    private String Description;//描述
    private Date OperateTime;//操作时间
    private String Nurse;//责任护士
    private String LeaveHospitalState;//出院状态
    private String PatientCondition;//病情
    private String PatientFileNO;//病人编号
    private Date OutHosDate;//出院时间
    private short InHosState;//在院状态
    private String LastBedNo;//最终床号
    private String EnterHospitalDate;//入院时间
    private String PatientState;//病人状态
    private Date DoctorAdviceOutHosDate;//医嘱出院时间

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getBedNO() {
        return BedNO;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getPatientName() {
        return PatientName;
    }

    public String getGender() {
        return Gender;
    }

    public Date getBirthday() {
        return Birthday;
    }

    public String getNation() {
        return Nation;
    }

    public String getNurseLevel() {
        return NurseLevel;
    }

    public String getDiagnosis() {
        return Diagnosis;
    }

    public Date getInHosDate() {
        return InHosDate;
    }

    public String getDoctor() {
        return Doctor;
    }

    public String getDescription() {
        return Description;
    }

    public Date getOperateTime() {
        return OperateTime;
    }

    public String getNurse() {
        return Nurse;
    }

    public String getLeaveHospitalState() {
        return LeaveHospitalState;
    }

    public String getPatientCondition() {
        return PatientCondition;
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

    public String getEnterHospitalDate() {
        return EnterHospitalDate;
    }

    public String getPatientState() {
        return PatientState;
    }

    public Date getDoctorAdviceOutHosDate() {
        return DoctorAdviceOutHosDate;
    }
}
