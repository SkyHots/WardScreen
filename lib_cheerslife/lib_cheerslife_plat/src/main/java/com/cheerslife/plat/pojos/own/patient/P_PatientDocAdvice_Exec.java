package com.cheerslife.plat.pojos.own.patient;


import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:
 */

public class P_PatientDocAdvice_Exec implements Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private int UUID;

    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private String DoctorAdviceNO;//主医嘱编号
    private String SubDoctorAdviceNO;//子医嘱编号
    private String DoctorAdviceType;//医嘱类型
    private String DoctorAdviceClassification;//医嘱分类
    private Date PlanExecTime;//计划执行时间
    private short DayExecTimes;//当日执行次数
    private Date FactExecTime;//实际执行时间
    private String FactExecNure;//实际执行人
    private String ExecDesc;//执行描述
    private short ExecStatus;//执行状态
    private String Remark;//备注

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
