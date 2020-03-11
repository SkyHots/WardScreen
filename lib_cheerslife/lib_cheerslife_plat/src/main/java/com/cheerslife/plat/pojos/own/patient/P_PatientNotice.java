package com.cheerslife.plat.pojos.own.patient;


import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/26
 * des: 病人注意事项
 */
public class P_PatientNotice implements Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private int UUID;

    private String MatterID;//记录ID
    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String MatterConfigID;//注意事项配置ID
    private boolean IsChange;//是否人工修改

}
