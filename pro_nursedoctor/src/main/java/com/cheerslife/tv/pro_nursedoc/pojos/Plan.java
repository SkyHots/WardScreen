package com.cheerslife.tv.pro_nursedoc.pojos;

import android.content.Context;
import android.content.res.Resources;

import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemExeRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_nursedoc.R;
import com.cheerslife.utils.StringUtils;
import com.google.common.collect.Lists;

import java.util.LinkedList;
import java.util.List;

/**
 * Author:rent
 * date:2018/12/12
 * des:
 */
public class Plan {
    public List<P_Nurse> nurses = Lists.newLinkedList();
    public LinkedList<P_Bed> beds = Lists.newLinkedList();

    public String groupName;

    public String getGroupName() {
        if (StringUtils.isNotBlank(groupName))
            return groupName;
        else
            return "";
    }

    public List<PlanPatient> patients = Lists.newLinkedList();

    public static class PlanPatient {
        public P_Patient p_patient;
        public P_Bed p_bed;
        public List<PlanPatientItem> items = Lists.newLinkedList();
        public List<PlanPatietTempItem> itemTemp = Lists.newLinkedList();
    }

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


    public short getTotal() {
        if (patients != null)
            return (short) patients.size();
        else
            return 0;
    }

    public short getItemSize(String filter) {
        if (StringUtils.isNullOrEmpty(filter))
            return 0;
        short size = 0;
        for (PlanPatient plan : patients) {
            for (PlanPatientItem items : plan.items) {
                if (items.itemSub != null && filter.equals(items.itemSub.getPeriodName())) {
                    size++;
                }
            }
        }
        return size;
    }

}
