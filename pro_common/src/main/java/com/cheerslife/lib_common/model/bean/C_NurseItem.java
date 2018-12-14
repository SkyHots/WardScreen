package com.cheerslife.lib_common.model.bean;

import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;

/**
 * Author:rent
 * date:2018/12/12
 * des: 公用数据业务处理后的bean 返回对象 护理信息集合
 */
public class C_NurseItem {
    public boolean isTemp;//是否体温数据

    public P_NurseItemRecord pNurseItemRecord;
    public P_NurseItemSub pnurseItemSub;
    public P_NurseItemRecordDetail pNurseItemRecordDetail;


    public P_NurseTempItem nurseTempItem;
    public P_NurseTempItemCondition condition;
}
