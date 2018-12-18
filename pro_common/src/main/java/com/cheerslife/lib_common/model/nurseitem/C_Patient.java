package com.cheerslife.lib_common.model.nurseitem;

import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemExeRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * Author:rent
 * date:2018/12/14
 * des: 病人相关信息集合
 */
public class C_Patient {
    public P_Patient p_patient;
    public P_Bed p_bed;
    public List<PlanPatientItem> items = Lists.newLinkedList();
    public List<PlanPatietTempItem> itemTemp = Lists.newLinkedList();

    public static class PlanPatientItem {
        public P_NurseItemRecord itemRecord;
        public P_NurseItemSub itemSub;
        public P_NurseItemRecordDetail itemRecordDetail;
        public List<P_NurseItemExeRecord> itemExeRecord = Lists.newLinkedList();
    }

    public static class PlanPatietTempItem {
        public P_NurseTempItemCondition tempItemCondition;
        public P_NurseTempItemSub tempItemSub;
        public P_NurseItem nurseItem;
    }
}
