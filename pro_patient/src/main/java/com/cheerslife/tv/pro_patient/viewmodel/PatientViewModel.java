package com.cheerslife.tv.pro_patient.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Looper;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.tv.pro_patient.pojos.PatientInfo;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/24
 * des:
 */
public class PatientViewModel extends AbsAndroidViewModel {
    public PatientViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {

    }

    @Override
    public void init(Context cx, Object... params) {
        new android.os.Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                notifyNuDoctor();
            }
        }, 3000);
    }

    private MutableLiveData<List<PatientInfo>> mPatients;

    public MutableLiveData<List<PatientInfo>> getPatients() {
        if (mPatients == null) {
            mPatients = new MutableLiveData<>();
        }
        return mPatients;
    }

    public void notifyNuDoctor() {
        getPatients().setValue(test1());
    }


    /******************数据源获取************w网络+数据库+缓存************************/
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
