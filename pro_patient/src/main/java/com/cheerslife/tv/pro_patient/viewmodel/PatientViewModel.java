package com.cheerslife.tv.pro_patient.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Looper;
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
    }

    @Override
    public void init(Context cx, Object... params) {
    }

    /***
     * 病人信息集合
     * */
    private MutableLiveData<List<PatientListItem>> mPatients;
    RealmResults<P_Patient> mPatientsResult;
    private final RealmChangeListener<RealmResults<P_Patient>> mPatientsChangeListeren = (p_patients) -> {
        if (LogLevel.LOG2) {
            VLog.i(TAG, "RealmResults<P_Patient> changed " + p_patients.size());

        }
    };
    RealmResults<P_PatientCost> mPatientCostResult;
    private final RealmChangeListener<RealmResults<P_PatientCost>> mPatientCostChangeListeren = (p_patientCosts) -> {
        if (LogLevel.LOG2) {
            VLog.i(TAG, "<RealmResults<P_PatientCost>  changed " + p_patientCosts.size());
        }

        long time = 0;
        if (LogLevel.LOG3)
            time = SystemClock.uptimeMillis();
        producePatientListItem();
        if (LogLevel.LOG3)
            VLog.i(TAG, "创建PatientListItem用时 " + (SystemClock.uptimeMillis() - time));

    };

    public MutableLiveData<List<PatientListItem>> getPatients() {
        if (mPatients == null) {
            mPatients = new MutableLiveData<>();
            mPatientsResult = Plat.getRealm().where(P_Patient.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            mPatientsResult.addChangeListener(mPatientsChangeListeren);
            mPatientCostResult = Plat.getRealm().where(P_PatientCost.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            mPatientCostResult.addChangeListener(mPatientCostChangeListeren);
            Plat.getRealm().addChangeListener(new RealmChangeListener<Realm>() {
                @Override
                public void onChange(Realm realm) {
                }
            });

        }
        return mPatients;
    }

    private void producePatientListItem() {
//        getPatients().setValue(test1());
        List<PatientListItem> patientListItemList = Lists.newArrayList();
        long time = 0;
        if (LogLevel.LOG3)
            time = SystemClock.uptimeMillis();
        RealmResults<P_Patient> p_patients =
                Plat.getRealm().where(P_Patient.class).equalTo("OfficeID", Plat.OFFICEID).findAll();
        if (LogLevel.LOG3)
            VLog.i(TAG, "查询RealmResults<P_Patient>用时 " + (SystemClock.uptimeMillis() - time));
        for (P_Patient patient : p_patients) {
            if (LogLevel.LOG3)
                time = SystemClock.uptimeMillis();
            P_PatientCost p_patientCost = Plat.getRealm().where(P_PatientCost.class).
                    equalTo("UUID", patient.getUUID()).findFirst();
            if (LogLevel.LOG3)
                VLog.i(TAG, "遍历RealmResults<P_Patient>用时 " + (SystemClock.uptimeMillis() - time));
            if (LogLevel.LOG3)
                time = SystemClock.uptimeMillis();
            PatientListItem patientListItem = new PatientListItem();
            patientListItem.cloneFromPatient(patient);
            patientListItem.cloneFromPatient(p_patientCost);
            if (LogLevel.LOG3)
                VLog.i(TAG, "创建PatientListItem用时 " + (SystemClock.uptimeMillis() - time));
            patientListItemList.add(patientListItem);

        }


    }


    /******************数据源获取************w网络+数据库+缓存************************/

    public void updateDate() {
    }


    private List<PatientInfo> test1() {
        List<PatientInfo> list = Lists.newArrayList();
        for (int i = 1; i < 80; i++) {
            list.add(new PatientInfo(i, "王明清", 32, "男", "2293548710",
                    "胃及十二指肠溃疡", "血压高", "农村医疗保险",
                    "王小峰", "2018-11-24"));
        }

        return list;
    }

    private PatientInfo test2() {
        return new PatientInfo(10, "王明清", 32, "男", "2293548710",
                "胃及十二指肠溃疡", "血压高", "农村医疗保险",
                "王小峰", "2018-11-24");
    }
}
