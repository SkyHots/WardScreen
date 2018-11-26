package com.cheerslife.lib_common.pojos.patient;

import com.cheerslife.lib_common.pojos.ComPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */
public class P_PatientDocAdvice_Exec extends ComPojo {
    private String InHosID;
    private short InHosTimes;
    private String OfficeID;
    private String DoctorAdviceNO;
    private String SubDoctorAdviceNO;
    private String DoctorAdviceType;
    private String DoctorAdviceClassification;
    private Date PlanExecTime;
    private short DayExecTimes;
    private Date FactExecTime;
    private String FactExecNure;
    private String ExecDesc;
    private short ExecStatus;
    private String Remark;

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

    public Date getPlanExecTime() {
        return PlanExecTime;
    }

    public short getDayExecTimes() {
        return DayExecTimes;
    }

    public Date getFactExecTime() {
        return FactExecTime;
    }

    public String getFactExecNure() {
        return FactExecNure;
    }

    public String getExecDesc() {
        return ExecDesc;
    }

    public short getExecStatus() {
        return ExecStatus;
    }

    public String getRemark() {
        return Remark;
    }
}
