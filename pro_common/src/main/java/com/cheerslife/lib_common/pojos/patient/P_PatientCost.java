package com.cheerslife.lib_common.pojos.patient;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:病人 费用信息表
 */
public class P_PatientCost extends ComPojo {

    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String OfficeID;//科室编号
    private float PrepaymentAmount;//预交款
    private float TotalConsumeAmount;//总花费
    private float BalanceAmount;//余额
    private String MedicalInsuranceType;//医保类型
    private String ContactPhone;//联系方式


    public String getInHosID() {
        return InHosID;
    }

    public short getInHosTimes() {
        return InHosTimes;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public float getPrepaymentAmount() {
        return PrepaymentAmount;
    }

    public float getTotalConsumeAmount() {
        return TotalConsumeAmount;
    }

    public float getBalanceAmount() {
        return BalanceAmount;
    }

    public String getMedicalInsuranceType() {
        return MedicalInsuranceType;
    }

    public String getContactPhone() {
        return ContactPhone;
    }
}
