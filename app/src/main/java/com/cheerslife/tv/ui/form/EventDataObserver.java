package com.cheerslife.tv.ui.form;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorDoctor;
import com.cheerslife.plat.pojos.own.door.P_DoorNurse;
import com.cheerslife.plat.pojos.own.door.P_PatientInfo;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;
import com.cheerslife.pojos.AbsObject;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;


import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;

/**
 * Author:rent
 * date:2019/6/10
 * des:
 */
public class EventDataObserver extends AbsObject {
    private String TAG = "EventDataObserver";

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Event.HttpRefreshEvent event) {
        EventUtils.unregist(this);
        doDataObserver();
    }

    @Override
    public void dispose() {
        if (RealmObject.isManaged(patient))
            patient = Plat.getRealm().copyFromRealm(patient);
//        RealmObject.removeAllChangeListeners(patient);
    }

    @Override
    public void init(Context cx, Object... params) {
        this.cx = cx;
        this.params = params;
        EventUtils.regist(this);
//        doDataObserver();
    }

    P_DoorBed patient = null;

    public void doDataObserver() {
        patient = Plat.getRealm().where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO)
                .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
        RealmObject.addChangeListener(patient, new RealmChangeListener<P_DoorBed>() {
            RealmResults<P_PatientMatter> patientEvents = null;
            P_DoorDoctor paitentDoor = null;
            P_DoorNurse patientNurse = null;
            P_PatientInfo patientInfo = null;
            P_PatientStat patientStat = null;

            @Override
            public void onChange(P_DoorBed p_patient) {
                Log.i(TAG, "P_DoorBed --------update-------->  onChange(P_DoorBed p_patient) ");
                if (patientEvents != null)
                    patientEvents.removeAllChangeListeners();
                if (paitentDoor != null)
                    RealmObject.removeAllChangeListeners(paitentDoor);
                if (patientNurse != null)
                    RealmObject.removeAllChangeListeners(patientNurse);
                if (patientInfo != null)
                    RealmObject.removeAllChangeListeners(patientInfo);
                if (patientStat != null)
                    RealmObject.removeAllChangeListeners(patientStat);
                if (!P_DoorBed.isValid(p_patient)) {
                    joinTaskHandler();
                    return;
                }
                patientEvents = Plat.getRealm().where(P_PatientMatter.class).equalTo("BedNO", Plat.BEDNO)
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID)
                        .sort("ShowOrder", Sort.ASCENDING).findAllAsync();
                patientEvents.addChangeListener(realmCollectionChangeListener);

                patientNurse = Plat.getRealm().where(P_DoorNurse.class).equalTo("BedNO", Plat.BEDNO)
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
                RealmObject.addChangeListener(patientNurse, patientNurseChangeListeren);

                paitentDoor = Plat.getRealm().where(P_DoorDoctor.class).equalTo("BedNO", Plat.BEDNO)
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
                RealmObject.addChangeListener(paitentDoor, patientDoctorChangeListeren);

                patientInfo = Plat.getRealm().where(P_PatientInfo.class).equalTo("InHosID", p_patient.getPatientInfo().getInHosID())
                        .equalTo("InHosTimes", p_patient.getPatientInfo().getInHosTimes())
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
                RealmObject.addChangeListener(patientInfo, patientInfoChangeListeren);

                patientStat = Plat.getRealm().where(P_PatientStat.class).equalTo("InHosID", p_patient.getPatientInfo().getInHosID())
                        .equalTo("InHosTimes", p_patient.getPatientInfo().getInHosTimes())
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
                RealmObject.addChangeListener(patientStat, patientSateChangeListeren);
                joinTaskHandler();
            }

            OrderedRealmCollectionChangeListener realmCollectionChangeListener = (o, changeSet) -> {
                if (changeSet.getState() == OrderedCollectionChangeSet.State.INITIAL) {
                    Log.i(TAG, "P_PatientEvent OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.INITIAL");
                } else if (changeSet.getState() == OrderedCollectionChangeSet.State.ERROR) {
                    LogFile.saveLog("some error occurred on the background evaluating the query", false);
                } else {
                    Log.i(TAG, "P_PatientEvent OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.UPDATE");
                }
                joinTaskHandler();
            };
            RealmChangeListener patientNurseChangeListeren = o -> {
                Log.i(TAG, "P_DoorNurse --------update-------->  onChange(P_DoorNurse patientNurse) ");
                joinTaskHandler();
            };

            RealmChangeListener patientDoctorChangeListeren = o -> {
                Log.i(TAG, "P_DoorDoctor --------update-------->  onChange(P_DoorDoctor patientDoctor) ");
                joinTaskHandler();
            };

            RealmChangeListener patientInfoChangeListeren = o -> {
                Log.i(TAG, "P_PatientInfo --------update-------->  onChange(P_PatientInfo patientInfo) ");
                joinTaskHandler();
            };

            RealmChangeListener patientSateChangeListeren = o -> {
                Log.i(TAG, "P_PatientStat --------update-------->  onChange(P_PatientStat patientStat) ");
                joinTaskHandler();
            };
        });

    }

    public void joinTaskHandler() {
        handler.removeMessages(11);
        handler.sendMessageDelayed(Message.obtain(handler, 11, null), 1500);
    }


    private static MyHandler handler = new MyHandler();

    public static class MyHandler extends Handler {
        MyHandler() {
            super(Looper.myLooper());
        }

        @Override
        public void dispatchMessage(Message msg) {
            super.dispatchMessage(msg);
        }

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == 11) {
                EventUtils.postEvent(new Event.PatientInfoAndPatientEvent());
            }
        }
    }
}
