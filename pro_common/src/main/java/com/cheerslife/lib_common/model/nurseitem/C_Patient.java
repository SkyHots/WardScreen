package com.cheerslife.lib_common.model.nurseitem;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTemp;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.google.common.collect.Lists;

import java.util.List;

import io.realm.Realm;
import io.realm.RealmObject;
import io.realm.RealmResults;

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
    public String patientStatus;//病危、病重

    public static class PlanPatientItem {
        public P_NurseItemRecord itemRecord;
        public P_NurseItemSub itemSub;
        public List<P_NurseItemRecordDetail> itemRecordDetail = Lists.newLinkedList();
        public List<P_RemindData> itemExeRecord = Lists.newLinkedList();

        public void copy(Realm realm) {
            if (itemRecord != null)
                itemRecord = realm.copyFromRealm(itemRecord);
            if (itemSub != null)
                itemSub = realm.copyFromRealm(itemSub);

            if (itemRecordDetail != null)
                itemRecordDetail = realm.copyFromRealm(itemRecordDetail);
            if (itemExeRecord != null)
                itemExeRecord = realm.copyFromRealm(itemExeRecord);
//            List<P_NurseItemRecordDetail> tem = Lists.newArrayList();
//            for (P_NurseItemRecordDetail detail : itemRecordDetail) {
//                tem.add(realm.copyFromRealm(detail));
//            }
//            itemRecordDetail.clear();
//            itemRecordDetail.addAll(tem);
//            List<P_NurseItemExeRecord> temp = Lists.newLinkedList();
//            for (P_NurseItemExeRecord record : itemExeRecord) {
//                if (record != null)
//                    temp.add(realm.copyFromRealm(record));
//            }
//            itemExeRecord.clear();
//            itemExeRecord.addAll(temp);
        }
    }

    public static class PlanPatietTempItem {
        public P_NurseTempItemCondition tempItemCondition;
        public P_NurseTempItem tempItem;
        public P_NurseItem nurseItem;
        public List<P_RemindData> itemExeRecord = Lists.newLinkedList();

        public void copy(Realm realm) {
            if (tempItemCondition != null)
                tempItemCondition = realm.copyFromRealm(tempItemCondition);
            if (tempItem != null)
                tempItem = realm.copyFromRealm(tempItem);
            if (nurseItem != null)
                nurseItem = realm.copyFromRealm(nurseItem);
            if (itemExeRecord != null)
                itemExeRecord = realm.copyFromRealm(itemExeRecord);
        }
    }

    public void copy(Realm realm) {
        if (p_patient != null)
            p_patient = realm.copyFromRealm(p_patient);
        if (p_bed != null)
            p_bed = realm.copyFromRealm(p_bed);

        for (PlanPatientItem item : items) {
            item.copy(realm);
        }

        for (PlanPatietTempItem temp : itemTemp) {
            temp.copy(realm);
        }
    }
}
