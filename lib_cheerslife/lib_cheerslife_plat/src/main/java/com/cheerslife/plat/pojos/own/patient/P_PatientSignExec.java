package com.cheerslife.plat.pojos.own.patient;

import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人—-体征记录明细表
 */
public class P_PatientSignExec implements Serializable {

    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String SignsName;//体征名称
    private String SignsValue;//体征值
    private Date RecordTime;//记录时间
    private String NurseName;//护士名称
    private String ValueDesc;//时间描述
    private String FormSource;//数据来源
    private Date OperateDate;//操作时间

    public String getOfficeID() {
        return OfficeID;
    }

    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getSignsName() {
        return SignsName;
    }

    public String getSignsValue() {
        return SignsValue;
    }

    public Date getRecordTime() {
        return RecordTime;
    }

    public String getNurseName() {
        return NurseName;
    }

    public String getValueDesc() {
        return ValueDesc;
    }

    public String getFormSource() {
        return FormSource;
    }

    public Date getOperateDate() {
        return OperateDate;
    }
}
