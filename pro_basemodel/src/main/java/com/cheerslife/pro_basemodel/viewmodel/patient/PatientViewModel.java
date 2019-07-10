package com.cheerslife.pro_basemodel.viewmodel.patient;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.pro_basemodel.viewmodel.pojos.PatientBedInfo;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.RealmChangeListener;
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
//        EventUtils.unregist(this);
    }

    @Override
    public void init(Context cx, Object... params) {
//        EventUtils.regist(this);
    }

    /***
     * 病人信息集合
     * */
    public MutableLiveData<List<P_DoorBed>> getPatients() {
        return mPatients;
    }

    private final MutableLiveData<List<P_DoorBed>> mPatients = new MutableLiveData<List<P_DoorBed>>() {
        RealmResults<P_DoorBed> mPatientsResult;

        @Override
        protected void onActive() {
            super.onActive();
            mPatientsResult = Plat.getRealm().where(P_DoorBed.class)
                    .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findAllAsync();
            mPatientsResult.addChangeListener(mBedChnageListeren);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (LogLevel.LOG3)
                VLog.i(TAG, "MutableLiveData<List<PatientListItem>>  onInactive ");
            mPatientsResult.removeChangeListener(mBedChnageListeren);
        }

        private OrderedRealmCollectionChangeListener<RealmResults<P_DoorBed>> mBedChnageListeren = new OrderedRealmCollectionChangeListener<RealmResults<P_DoorBed>>() {
            @Override
            public void onChange(RealmResults<P_DoorBed> p_doorBeds, OrderedCollectionChangeSet changeSet) {
                if (changeSet.getState() == OrderedCollectionChangeSet.State.INITIAL) {
                    Log.i(TAG, "P_DoorBed OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.INITIAL");
                    mPatients.postValue(p_doorBeds);
                } else if (changeSet.getState() == OrderedCollectionChangeSet.State.ERROR) {
                    LogFile.saveLog("some error occurred on the background evaluating the query", false);
                } else {
                    Log.i(TAG, "P_DoorBed OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.UPDATE");
                    mPatients.postValue(p_doorBeds);
                }
            }
        };
    };


    /***
     * 病床信息
     * */
    public MutableLiveData<PatientBedInfo> getPatientBedInfo() {
        return mPatientBedInfo;
    }

    private final MutableLiveData<PatientBedInfo> mPatientBedInfo = new MutableLiveData<PatientBedInfo>() {
        @Override
        protected void onActive() {
            super.onActive();
            EventUtils.regist(this);
            postValue(getData());
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            EventUtils.unregist(this);
        }

        @Subscribe(threadMode = ThreadMode.MAIN)
        public void onEvent(Event.PatientInfoAndPatientEvent event) {
            postValue(getData());
        }

        private PatientBedInfo getData() {
            Log.i("EventDataObserver", " getData  getData  getData ---------------");
            PatientBedInfo patientBedInfo = null;
            P_Patient patient = Plat.getRealm().where(P_Patient.class)
                    .equalTo("BedNO", Plat.BEDNO)
                    .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
            if (patient == null)
                return patientBedInfo;
            patientBedInfo = new PatientBedInfo();
            patientBedInfo.patient = patient;

            patientBedInfo.patientEventList = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", patient.getInHosID())
                    .equalTo("InHosID", patient.getInHosID())
                    .equalTo("InHosTimes", patient.getInHosTimes())
                    .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID)
                    .notEqualTo("icon", "-1")
                    .distinct("content")
                    .sort("order", Sort.ASCENDING).findAllAsync();
            return patientBedInfo;
        }

    };
}
