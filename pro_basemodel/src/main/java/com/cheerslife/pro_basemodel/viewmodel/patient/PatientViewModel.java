package com.cheerslife.pro_basemodel.viewmodel.patient;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.third.EventUtils;

import java.util.List;

import io.realm.RealmChangeListener;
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
            mPatientsResult = Plat.getRealm().where(P_DoorBed.class).equalTo("OfficeID", Plat.OFFICEID).equalTo("WardID", Plat.WARDID)
                    .equalTo("isNew", true).findAllAsync();
            mPatientsResult.addChangeListener(mBedChnageListeren);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (LogLevel.LOG3)
                VLog.i(TAG, "MutableLiveData<List<PatientListItem>>  onInactive ");
            mPatientsResult.removeChangeListener(mBedChnageListeren);
        }

        private RealmChangeListener<RealmResults<P_DoorBed>> mBedChnageListeren = this::postValue;
    };
}
