package com.cheerslife.tv.pro_patient.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.SystemClock;
import android.support.annotation.NonNull;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.tv.pro_patient.pojos.PatientInfo;
import com.cheerslife.tv.pro_patient.pojos.PatientListItem;
import com.cheerslife.utils.VLog;
import com.google.common.collect.Lists;

import java.util.List;

import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmModel;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_patient.pojos.PatientDetail;
import com.cheerslife.tv.pro_patient.pojos.PatientInfo;
import com.cheerslife.tv.pro_patient.pojos.BedPatientListItem;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;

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
        mPatientCostResult.removeAllChangeListeners();
        mPatientsEvent.removeAllChangeListeners();
        patientDetailMap.clear();
    }

    @Override
    public void init(Context cx, Object... params) {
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
            mPatientsResult = Plat.getRealm().where(P_Patient.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            mPatientsResult.addChangeListener(mPatientsChangeListeren);

            mPatientCostResult = Plat.getRealm().where(P_PatientCost.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            mPatientCostResult.addChangeListener(mPatientCostChangeListeren);

            mPatientsEvent = Plat.getRealm().where(P_PatientEvent.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            mPatientsEvent.addChangeListener(mPatientsEventChangeListeren);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (LogLevel.LOG3)
                VLog.i(TAG, "MutableLiveData<List<PatientListItem>>  onInactive ");
            mPatientsResult.removeChangeListener(mPatientsChangeListeren);

            mPatientCostResult.removeChangeListener(mPatientCostChangeListeren);
        }
    };

    public MutableLiveData<List<BedPatientListItem>> getPatients() {
        return mPatients;
    }

    RealmResults<P_Patient> mPatientsResult;
    private final RealmChangeListener<RealmResults<P_Patient>> mPatientsChangeListeren = (p_patients) -> {
        if (LogLevel.LOG2) {
            VLog.i(TAG, "RealmResults<P_Patient> changed " + p_patients.size());
        }
        long time = 0;
        if (LogLevel.LOG3)
            time = SystemClock.uptimeMillis();
        producePatientListItem();
        if (LogLevel.LOG3)
            VLog.i(TAG, "producePatientListItem()用时 " + (SystemClock.uptimeMillis() - time));
    };
    RealmResults<P_PatientCost> mPatientCostResult;
    private final RealmChangeListener<RealmResults<P_PatientCost>> mPatientCostChangeListeren = (p_patientCosts) -> {
        if (LogLevel.LOG2) {
            VLog.i(TAG, "<RealmResults<P_PatientCost>  changed " + p_patientCosts.size());
        }


    };
    RealmResults<P_PatientEvent> mPatientsEvent;
    private final RealmChangeListener<RealmResults<P_PatientEvent>> mPatientsEventChangeListeren = (p_patientevents) -> {
        if (LogLevel.LOG2) {
            VLog.i(TAG, "RealmChangeListener<RealmResults<P_PatientEvent>> changed "
                    + p_patientevents.size());
        }
    };

    private void producePatientListItem() {
        List<BedPatientListItem> bedPatientListItemList = Lists.newArrayList();
        RealmResults<P_Bed> beds = Plat.getRealm().where(P_Bed.class).equalTo("OfficeID", Plat.OFFICEID).findAll();
        if (beds != null)
            for (P_Bed bed : beds) {
                BedPatientListItem bedPatientListItem = new BedPatientListItem();
                bedPatientListItem.bedNo = bed.getBedNo();
                bedPatientListItemList.add(bedPatientListItem);
                P_ColorConfig colorConfig1 = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level",
                        "特级护理").findFirst();
                P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO",
                        bed.getBedNo()).findFirst();
                if (patient == null)
                    continue;
                P_ColorConfig colorConfig = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level",
                        patient.getNurseLevel()).findFirst();
                bedPatientListItem.bgColor = colorConfig.getFirstColor();
                bedPatientListItem.cloneFromPatient(patient);


                P_PatientCost p_patientCost = Plat.getRealm().where(P_PatientCost.class).
                        equalTo("UUID", patient.getUUID()).findFirst();
                if (p_patientCost != null)
                    bedPatientListItem.cloneFromPatient(p_patientCost);
                RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                        .equalTo("InHosTimes", patient.getInHosTimes())
                        .equalTo("OfficeID", patient.getOfficeID()).equalTo("IsStop", false).findAll();
                bedPatientListItem.setEventList(patientEvents);
            }
        RealmResults<P_Patient> patients = Plat.getRealm().where(P_Patient.class).
                equalTo("OfficeID", Plat.OFFICEID).findAll();
        if (patients != null)
            for (P_Patient patient : patients) {
                if (patient != null && (StringUtils.isNullOrEmpty(patient.getBedNO()) || "null".equalsIgnoreCase(patient.getBedNO()))) {
                    BedPatientListItem bedPatientListItem = new BedPatientListItem();
                    bedPatientListItem.cloneFromPatient(patient);

                    P_PatientCost p_patientCost = Plat.getRealm().where(P_PatientCost.class).
                            equalTo("UUID", patient.getUUID()).findFirst();
                    bedPatientListItem.cloneFromPatient(p_patientCost);
                    RealmResults<P_PatientEvent> patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes())
                            .equalTo("OfficeID", patient.getOfficeID()).equalTo("IsStop", false).findAll();
                    bedPatientListItem.setEventList(patientEvents);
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
        MutableLiveData<PatientDetail> livaeData = new MutableLiveData<PatientDetail>() {
            int ID = UUID;

            P_Patient patient;
            PatientDetail detail = new PatientDetail();

            @Override
            protected void onActive() {
                super.onActive();
                patient = Plat.getRealm().where(P_Patient.class).equalTo("UUID", ID).findFirstAsync();
                RealmObject.addChangeListener(patient, patient -> {
                    detail.patient = patient;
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
}
