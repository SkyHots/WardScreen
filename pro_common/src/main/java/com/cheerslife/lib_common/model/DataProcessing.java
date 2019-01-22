package com.cheerslife.lib_common.model;

import com.cheerslife.lib_common.model.bean.C_NurseItem;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.TreeMap;

import io.realm.RealmList;
import io.realm.RealmResults;

/**
 * Author:rent
 * date:2018/12/12
 * des:业务数据公共逻辑部分
 */
public class DataProcessing {

    /**
     * des:床号转换病人
     */
    public List<P_Patient> getBedToPatient(List<P_Bed> bedList) {
        if (bedList == null)
            return Lists.newLinkedList();
        List<P_Patient> patients = Lists.newLinkedList();
        for (P_Bed bed : bedList) {
            P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bed.getBedNo())
                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew",true).findFirst();
            if (patient != null)
                patients.add(patient);
        }
        return patients;
    }

    /**
     * des:获取所有病人的护理项目
     */
    public TreeMap<P_Patient, List<C_NurseItem>> getNurseItemByPatients(List<P_Patient> patients) {
        TreeMap<P_Patient, List<C_NurseItem>> map = Maps.newTreeMap();
        if (patients == null)
            return map;
        for (P_Patient patient : patients) {
            if (patient != null)
                map.put(patient, getNurseItemByPatient(patient));
        }
        return map;
    }

    /**
     * des:获取单个病人的护理项目
     */
    public List<C_NurseItem> getNurseItemByPatient(P_Patient patient) {
        List<C_NurseItem> cNurseItems = Lists.newLinkedList();
        if (patient == null)
            return cNurseItems;
        RealmResults<P_NurseItemRecord> itemRecords = Plat.getRealm().where(P_NurseItemRecord.class).equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosTimes", patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew",true)
                .findAll();
        if (itemRecords != null) {
            for (P_NurseItemRecord itemRecord : itemRecords) {
                P_NurseItemSub results = Plat.getRealm().where(P_NurseItemSub.class).equalTo("PeriodID", itemRecord.getPeriodID())
                        .equalTo("ItemID", itemRecord.getItemID())
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew",true).findFirst();
                if (results != null) {
                    C_NurseItem c_nurseItem = new C_NurseItem();
                    c_nurseItem.isTemp = false;
                    c_nurseItem.pNurseItemRecord = itemRecord;
                    c_nurseItem.pnurseItemSub = results;
                    P_NurseItemRecordDetail detail = Plat.getRealm().where(P_NurseItemRecordDetail.class).equalTo("DetailId", itemRecord.getDetailID())
                            .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew",true).findFirst();
                    c_nurseItem.pNurseItemRecordDetail = detail;
                    cNurseItems.add(c_nurseItem);
                }
            }
        }
        RealmResults<P_NurseTempItemCondition> tempRecords = Plat.getRealm().where(P_NurseTempItemCondition.class).equalTo("InHosID", patient.getInHosID())
                .equalTo("InHosTimes", patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew",true)
                .findAll();
        if (tempRecords != null) {
            for (P_NurseTempItemCondition condition : tempRecords) {
                P_NurseTempItem tempItem = Plat.getRealm().where(P_NurseTempItem.class).equalTo("FrequencyID", condition.getConditionID())
                        .equalTo("OfficeID", Plat.OFFICEID)
                        .equalTo("isNew",true)
                        .findFirst();
                if (tempItem != null) {
                    C_NurseItem c_nurseItem = new C_NurseItem();
                    c_nurseItem.isTemp = true;
                    c_nurseItem.condition = condition;
                    c_nurseItem.nurseTempItem = tempItem;
                    cNurseItems.add(c_nurseItem);
                }
            }
        }

        return cNurseItems;
    }
}
