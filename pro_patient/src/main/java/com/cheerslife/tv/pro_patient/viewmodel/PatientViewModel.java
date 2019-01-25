package com.cheerslife.tv.pro_patient.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.SystemClock;
import android.support.annotation.NonNull;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Advice;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.patient.P_PatientItemRecord;
import com.cheerslife.plat.pojos.own.patient.P_PatientRecord;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.pojos.PatientInfo;
import com.cheerslife.tv.pro_patient.pojos.BedPatientListItem;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;

/**
 * Author:rent
 * date:2018/11/24
 * des:
 */
public class PatientViewModel extends AbsAndroidViewModel {
    private static final String TAG = APPTAG.ROOTTAG + "PatientViewModel";

    public PatientViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
        mPatientsResult.removeAllChangeListeners();
        patientDetailMap.clear();
        EventUtils.unregist(this);
    }

    @Override
    public void init(Context cx, Object... params) {
        EventUtils.regist(this);
    }

    /***
     * 病人信息集合
     * */
    private final MutableLiveData<List<BedPatientListItem>> mPatients = new MutableLiveData<List<BedPatientListItem>>() {
        @Override
        protected void onActive() {
            super.onActive();
            if (LogLevel.LOG3)
                VLog.i(TAG, "MutableLiveData<List<PatientListItem>>  onActive ");
            mPatientsResult = Plat.getRealm().where(P_Patient.class).equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAllAsync();
            mPatientsResult.addChangeListener(mPatientsChangeListeren);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (LogLevel.LOG3)
                VLog.i(TAG, "MutableLiveData<List<PatientListItem>>  onInactive ");
            mPatientsResult.removeChangeListener(mPatientsChangeListeren);
        }
    };

    public MutableLiveData<List<BedPatientListItem>> getPatients() {
        return mPatients;
    }

    RealmResults<P_Patient> mPatientsResult;
    private final RealmChangeListener<RealmResults<P_Patient>> mPatientsChangeListeren = (p_patients) -> {
        producePatientListItem();
    };

    private void producePatientListItem() {
        List<BedPatientListItem> bedPatientListItemList = Lists.newArrayList();
        RealmResults<P_Bed> beds = Plat.getRealm().where(P_Bed.class).equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAll();
        if (beds != null)
            for (P_Bed bed : beds) {
                BedPatientListItem bedPatientListItem = new BedPatientListItem();
                bedPatientListItem.bedNo = bed.getBedNo();
                bedPatientListItemList.add(bedPatientListItem);
                P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO",
                        bed.getBedNo()).equalTo("isNew", true).findFirst();
                if (patient == null) {
                    bedPatientListItem.isEmptyBed = true;
                    continue;
                }
                if(patient.getInHosID().equals("PID0019")){
                    int i=0;
                    i++;
                }

                P_ColorConfig colorConfig = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level",
                        patient.getNurseLevel()).equalTo("isNew", true).findFirst();
                if (colorConfig != null) {
                    bedPatientListItem.bgColor = colorConfig.getFirstColor();

                }
                bedPatientListItem.cloneFromPatient(patient);

                P_PatientCost p_patientCost = Plat.getRealm().where(P_PatientCost.class).
                        equalTo("UUID", patient.getUUID()).equalTo("isNew", true).findFirst();
                if (p_patientCost != null)
                    bedPatientListItem.cloneFromPatient(p_patientCost);
                RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class)
                        .equalTo("InHosID", patient.getInHosID())
                        .equalTo("InHosTimes", patient.getInHosTimes())
                        .equalTo("OfficeID", patient.getOfficeID())
                        .equalTo("isNew", true)
                        .notEqualTo("icon", "-1")
                        .distinct("content")
                        .sort("order", Sort.ASCENDING).findAll();
                if (patientEvents != null)
                    bedPatientListItem.setEventList(patientEvents);
                P_PatientEvent event = Plat.getRealm().where(P_PatientEvent.class)
                        .equalTo("InHosID", patient.getInHosID())
                        .equalTo("InHosTimes", patient.getInHosTimes())
                        .equalTo("OfficeID", patient.getOfficeID())
                        .equalTo("isNew", true)
                        .beginGroup()
                        .equalTo("EventName", "病危")
                        .or()
                        .equalTo("EventName", "病重")
                        .endGroup()
                        .findFirst();
                if (event != null) {
                    if ("病危".equals(event.getEventName()))
                        bedPatientListItem.patientStatus = "危";
                    else if ("病重".equals(event.getEventName()))
                        bedPatientListItem.patientStatus = "重";
                    else
                        bedPatientListItem.patientStatus = "";
                } else
                    bedPatientListItem.patientStatus = "";

            }
        RealmResults<P_Patient> patients = Plat.getRealm().where(P_Patient.class).
                equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew", true).findAll();
        if (patients != null)
            for (P_Patient patient : patients) {
                if (patient != null && (StringUtils.isNullOrEmpty(patient.getBedNO()) || "null".equalsIgnoreCase(patient.getBedNO()))) {
                    BedPatientListItem bedPatientListItem = new BedPatientListItem();
                    bedPatientListItem.cloneFromPatient(patient);

                    P_PatientCost p_patientCost = Plat.getRealm().where(P_PatientCost.class).
                            equalTo("UUID", patient.getUUID())
                            .equalTo("isNew", true).findFirst();
                    if (p_patientCost != null)
                        bedPatientListItem.cloneFromPatient(p_patientCost);
                    RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes())
                            .equalTo("isNew", true)
                            .equalTo("OfficeID", patient.getOfficeID())
                            .notEqualTo("icon", "-1")
                            .distinct("content")
                            .sort("order", Sort.ASCENDING).findAll();
                    if (patientEvents != null)
                        bedPatientListItem.setEventList(patientEvents);
                    P_PatientEvent event = Plat.getRealm().where(P_PatientEvent.class)
                            .equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes())
                            .equalTo("OfficeID", patient.getOfficeID())
                            .equalTo("isNew", true)
                            .beginGroup()
                            .equalTo("EventName", "病危")
                            .or()
                            .equalTo("EventName", "病重")
                            .endGroup()
                            .findFirst();
                    if (event != null) {
                        if ("病危".equals(event.getEventName()))
                            bedPatientListItem.patientStatus = "危";
                        else if ("病重".equals(event.getEventName()))
                            bedPatientListItem.patientStatus = "重";
                        else
                            bedPatientListItem.patientStatus = "";
                    } else
                        bedPatientListItem.patientStatus = "";
                    bedPatientListItemList.add(bedPatientListItem);
                }
            }
        getPatients().postValue(bedPatientListItemList);
    }


    /**
     * 获取护理病人详细信息 非同步
     */
    private Map<Integer, MutableLiveData<PatientDetail>> patientDetailMap = new HashMap<>();

    public MutableLiveData<PatientDetail> getDetaildLiveData(int UUID) {
        if (patientDetailMap.containsKey(UUID)) {
            return patientDetailMap.get(UUID);
        }
        MutableLiveData<PatientDetail> livaeData = new AbsMutableLiveData<PatientDetail>() {
            int ID = UUID;

            P_Patient patient;
            PatientDetail detail = new PatientDetail();

            protected void onActive() {
                super.onActive();
                patient = Plat.getRealm().where(P_Patient.class).equalTo("UUID", ID)
                        .equalTo("isNew", true).findFirstAsync();
                RealmObject.addChangeListener(patient, patient -> {
                    getPatientNurse(patient, detail, Plat.getRealm());
                    postValue(detail);
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                RealmObject.removeAllChangeListeners(patient);
                patientDetailMap.remove(UUID);
            }

        };
        patientDetailMap.put(UUID, livaeData);
        return livaeData;
    }

    private void getPatientNurse(P_Patient patient, PatientDetail detail, Realm realm) {
        if (patient != null) {
            detail.patient = patient;
            P_PatientCost cost = realm.where(P_PatientCost.class).equalTo("InHosID", patient.getInHosID())
                    .equalTo("InHosTimes", patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true)
                    .findFirst();
            detail.cost = cost;

            C_Patient planPatient = new C_Patient();
            planPatient.p_patient = patient;
            List<P_NurseItemRecord> nurseItemRecords = realm.where(P_NurseItemRecord.class).equalTo("InHosID", patient.getInHosID())
                    .equalTo("InHosTimes", patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true)
                    .findAll();
            List<P_NurseTempItemCondition> itemConditions = realm.where(P_NurseTempItemCondition.class).equalTo("InHosID", patient.getInHosID()).equalTo("InHosTimes",
                    patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true).findAll();
            if (nurseItemRecords != null) {
                for (P_NurseItemRecord record : nurseItemRecords) {
                    C_Patient.PlanPatientItem planPatientItem = new C_Patient.PlanPatientItem();
                    planPatientItem.itemRecord = record;

                    P_NurseItemSub itemSub = realm.where(P_NurseItemSub.class).equalTo("PeriodID", record.getPeriodID())
                            .equalTo("ItemID", record.getItemID())
                            .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                    RealmResults<P_NurseItemRecordDetail> itemRecordDetail = realm.where(P_NurseItemRecordDetail.class).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("DetailId", record.getDetailID()).equalTo("isNew", true).findAll();
                    planPatientItem.itemRecordDetail.addAll(itemRecordDetail);
                    if (itemSub != null) {
                        planPatientItem.itemSub = itemSub;
                        List<P_RemindData> itemExeRecords = realm.where(P_RemindData.class).equalTo("InHosID", patient.getInHosID())
                                .equalTo("InHosTimes", patient.getInHosTimes())
                                .equalTo("PeriodID", record.getPeriodID())
                                .greaterThan("TimeRecord", new Date(TimeUtils.getNowTime()))
                                .equalTo("OfficeID", Plat.OFFICEID).sort("TimeRecord", Sort.ASCENDING)
                                .equalTo("isNew", true).findAll();
                        if (itemExeRecords != null) {
                            planPatientItem.itemExeRecord.addAll(itemExeRecords);

                        }
                    }
                    planPatient.items.add(planPatientItem);
                }
            }

            if (itemConditions != null) {
                for (P_NurseTempItemCondition condition : itemConditions) {
                    C_Patient.PlanPatietTempItem tempItem = new C_Patient.PlanPatietTempItem();
                    P_NurseTempItem nurseTempItem = realm.where(P_NurseTempItem.class).equalTo("FrequencyID", condition.getConditionID())
                            .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                    P_NurseItem nurseItem = realm.where(P_NurseItem.class).equalTo("ItemID",
                            nurseTempItem.getItemID()).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    tempItem.tempItemCondition = condition;
                    tempItem.tempItem = nurseTempItem;
                    tempItem.nurseItem = nurseItem;
                    List<P_RemindData> itemExeRecords = realm.where(P_RemindData.class).equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes())
                            .equalTo("PeriodID", condition.getConditionID())
                            .greaterThan("TimeRecord", new Date(TimeUtils.getNowTime()))
                            .equalTo("OfficeID", Plat.OFFICEID).sort("TimeRecord", Sort.ASCENDING)
                            .equalTo("isNew", true).findAll();
                    if (itemExeRecords != null) {
                        tempItem.itemExeRecord.addAll(itemExeRecords);
                    }
                    planPatient.itemTemp.add(tempItem);
                }
            }
            detail.patientItem = planPatient;
        }
    }

    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onEvent(Event.PatientDetailRequest event) {
        PatientDetail detail = new PatientDetail();
        Realm realm = Realm.getDefaultInstance();
        P_Patient patient = realm.where(P_Patient.class).equalTo("UUID", event.UUID)
                .equalTo("isNew", true).findFirst();
        getPatientNurse(patient, detail, realm);
        detail.patient = realm.copyFromRealm(detail.patient);
        detail.cost = realm.copyFromRealm(detail.cost);
        detail.patientItem.copy(realm);
        EventUtils.postEvent(new Event.PatientDetailRespone(detail.patient, detail.cost, detail.patientItem));
        realm.close();
    }

    /**
     * 获取医嘱信息
     */
    public void getDocAdvice(String inhosid, int inhosTimes, String methodType, Callback<List<P_Advice>> callback) {
        HttpRestCloudService.QueryMedordByInhosId(inhosid, inhosTimes, methodType, callback);
    }


    /**
     * 获取病人详情
     */
    public P_Patient getPatient(int UUID) {
        return Plat.getRealm().where(P_Patient.class).equalTo("UUID", UUID).equalTo("isNew", true).findFirst();
    }

    /**
     * 获取病人护理记录单子
     */
    public void getPatientRecords(String inhosid, Callback<String[][]> callback) {
        RealmResults<P_PatientItemRecord> list = Plat.getRealm().where(P_PatientItemRecord.class)
                .equalTo("isNew", true).findAll();


        HttpRestCloudService.GetAllSignsDetailRecord(Plat.OFFICEID, inhosid, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE), new Callback<List<P_PatientRecord>>() {
            @Override
            public void onSuccess(List<P_PatientRecord> data) {
                Map<String, List<P_PatientRecord>> mapdata = data.stream()
                        .collect(Collectors.groupingBy
                                (P_PatientRecord::getRecordTime, LinkedHashMap::new, Collectors.toList()));
                List<String> collection = Lists.newArrayList();
                if (list != null) {
                    Map<String, List<P_PatientItemRecord>> map = list.stream().collect(Collectors.groupingBy(P_PatientItemRecord::getSignsName));
                    if (map != null && map.size() > 0) {
                        collection.addAll(map.keySet());
                    }
                }
                if (collection.isEmpty())
                    collection.addAll(data.stream().collect(Collectors.groupingBy(P_PatientRecord::getSignsName)).keySet());
                TreeSet<String> settitle = Sets.newTreeSet((o1, o2) -> {
                    if (o1.length() > o2.length())
                        return 1;
                    else
                        return -1;
                });
                settitle.addAll(collection);

                String[][] map_str = new String[mapdata.size() + 1][settitle.size() + 1];
                if (mapdata.size() > 0 && settitle.size() > 0) {
                    String[] title = map_str[0];
                    String[] tem = new String[settitle.size()];
                    settitle.toArray(tem);
                    for (int i = 0; i < title.length; i++) {
                        if (i == 0) {
                            title[0] = "记录时间";
                        } else {
                            title[i] = tem[i - 1];
                        }
                    }
                    int i = 0;
                    for (Map.Entry<String, List<P_PatientRecord>> entry : mapdata.entrySet()) {
                        i++;
                        Map<String, String> itemMap = entry.getValue().stream().collect(Collectors.toMap(P_PatientRecord::getSignsName, P_PatientRecord::getSignsValue));
                        for (int j = 0; j < map_str[i].length; j++) {
                            if (j == 0) {
                                map_str[i][j] = entry.getKey();
                            } else {
                                if (itemMap.containsKey(map_str[0][j])) {
                                    map_str[i][j] = itemMap.get(map_str[0][j]);
                                }
                            }
                        }
                    }
                }else{
                    String[] title = map_str[0];
                    String[] tem = new String[settitle.size()];
                    settitle.toArray(tem);
                    for (int i = 0; i < title.length; i++) {
                        if (i == 0) {
                            title[0] = "记录时间";
                        } else {
                            title[i] = tem[i - 1];
                        }
                    }
                }
                callback.onSuccess(map_str);
            }

            @Override
            public void onFailure(Throwable t) {
                callback.onFailure(null);
            }
        });
    }

}
