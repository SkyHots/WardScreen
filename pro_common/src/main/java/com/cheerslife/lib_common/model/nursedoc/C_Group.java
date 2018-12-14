package com.cheerslife.lib_common.model.nursedoc;

import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.patient.P_Patient;

import java.util.LinkedHashMap;
import java.util.Set;

/**
 * Author:rent
 * date:2018/12/12
 * des:管床分组分享信息
 */
public class C_Group {
    public P_UserGroup userGroup;
    public Set<P_Nurse> nurses;
    public LinkedHashMap<String, P_Patient> beds;
}
