package com.cheerslife.pro_basemodel.viewmodel.patient;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.APPTAG;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.pro_basemodel.viewmodel.pojos.PatientBedInfo;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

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
    }

    @Override
    public void init(Context cx, Object... params) {
    }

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
            PatientBedInfo patientBedInfo = new PatientBedInfo();
            P_DoorBed patient = MMKVUtils.readP_DoorBed();
            patientBedInfo.patient = patient;
            if (patient == null || patient.getPatientInfo() == null)
                return patientBedInfo;
            patientBedInfo.patientEventList = MMKVUtils.readP_PatientMatter();
            patientBedInfo.patientStat = MMKVUtils.readP_PatientStat();
            return patientBedInfo;
        }

    };
}
