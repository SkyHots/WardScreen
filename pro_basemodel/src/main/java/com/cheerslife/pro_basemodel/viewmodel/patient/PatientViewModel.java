package com.cheerslife.pro_basemodel.viewmodel.patient;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.APPTAG;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_PatientInfo;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;
import com.cheerslife.pro_basemodel.viewmodel.pojos.PatientBedInfo;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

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
            PatientBedInfo patientBedInfo = new PatientBedInfo();
            P_DoorBed patient = MMKVUtils.readP_DoorBed();

            patientBedInfo.patient = patient;
            if (patient == null || patient.getPatientInfo() == null)
                return patientBedInfo;
            List<P_PatientMatter> patientEventList = MMKVUtils.readP_PatientMatter();

            ArrayList<P_PatientMatter> pPatientMatters = new ArrayList<>();
            for (P_PatientMatter pPatientMatter : patientEventList) {
                pPatientMatters.add(pPatientMatter);
                String orderContent = pPatientMatter.getOrderContent();
                String[] split = orderContent.split(" ");
                if (split.length > 3) {
                    P_PatientMatter matter = new P_PatientMatter();
                    matter.setBackgroundColor(pPatientMatter.getBackgroundColor());
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < split.length; i++) {
                        if (i > 2)
                            sb.append(split[i]);
                    }
                    matter.setIconPath(pPatientMatter.getIconPath());
                    matter.setMatterName(sb.toString());
                    matter.setSecondMenu(true);
                    pPatientMatters.add(matter);
                }
            }
            patientBedInfo.patientEventList = pPatientMatters;
            P_PatientInfo patientInfo = patient.getPatientInfo();
            P_PatientStat patientStat = MMKVUtils.readP_PatientStat();
            patientBedInfo.patientStat = patientStat;
            return patientBedInfo;
        }

    };
}
