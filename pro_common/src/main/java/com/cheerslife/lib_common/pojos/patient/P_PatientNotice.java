package com.cheerslife.lib_common.pojos.patient;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des: 病人注意事项
 */
public class P_PatientNotice extends ComPojo {
    private String MatterID;//记录ID
    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String MatterConfigID;//注意事项配置ID
    private boolean IsChange;//是否人工修改

}
