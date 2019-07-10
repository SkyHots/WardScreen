package com.cheerslife.tv.ui.form;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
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
        RealmObject.removeAllChangeListeners(patient);
    }

    @Override
    public void init(Context cx, Object... params) {
        this.cx = cx;
        this.params = params;
        EventUtils.regist(this);
//        doDataObserver();
    }

    P_Patient patient = null;

    public void doDataObserver() {
        patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", Plat.BEDNO)
                .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirstAsync();
        Log.i(TAG, "doDataObserver  " + patient);
        RealmObject.addChangeListener(patient, new RealmChangeListener<P_Patient>() {
            RealmResults<P_PatientEvent> patientEvents = null;

            @Override
            public void onChange(P_Patient p_patient) {
                Log.i(TAG, Plat.BEDNO + " update " + p_patient);
                if (patientEvents != null)
                    patientEvents.removeAllChangeListeners();
                if (p_patient == null) {
                    joinTaskHandler();
                    return;
                }
                patientEvents = Plat.getRealm().where(P_PatientEvent.class).equalTo("InHosID", p_patient.getInHosID())
                        .equalTo("InHosID", p_patient.getInHosID())
                        .equalTo("InHosTimes", p_patient.getInHosTimes())
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID)
                        .notEqualTo("icon", "-1")
                        .distinct("content")
                        .sort("order", Sort.ASCENDING).findAllAsync();
                patientEvents.addChangeListener(realmCollectionChangeListener);
                joinTaskHandler();
            }

            OrderedRealmCollectionChangeListener realmCollectionChangeListener = new OrderedRealmCollectionChangeListener() {
                @Override
                public void onChange(Object o, OrderedCollectionChangeSet changeSet) {
                    if (changeSet.getState() == OrderedCollectionChangeSet.State.INITIAL) {
                        Log.i(TAG, "P_PatientEvent OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.INITIAL");
                    } else if (changeSet.getState() == OrderedCollectionChangeSet.State.ERROR) {
                        LogFile.saveLog("some error occurred on the background evaluating the query", false);
                    } else {
                        Log.i(TAG, "P_PatientEvent OrderedCollectionChangeSet    OrderedCollectionChangeSet.State.UPDATE");
                    }
                    joinTaskHandler();
                }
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
