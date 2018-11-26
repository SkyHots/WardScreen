package com.cheerslife.lib_common.pojos.patient;

import com.cheerslife.lib_common.pojos.ComPojo;

import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人-状态信息表
 */
public class P_PatientStatus extends ComPojo {

    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String LSP_OfficeID;//病人-_科室编号
    private String Status;//状态
    private Date StartTime;//开始时间
    private Date EndTime;//失效时间

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getLSP_OfficeID() {
        return LSP_OfficeID;
    }

    public String getStatus() {
        return Status;
    }

    public Date getStartTime() {
        return StartTime;
    }

    public Date getEndTime() {
        return EndTime;
    }
}
