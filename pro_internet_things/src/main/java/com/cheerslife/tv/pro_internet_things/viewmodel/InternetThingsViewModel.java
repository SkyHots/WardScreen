package com.cheerslife.tv.pro_internet_things.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.tv.pro_internet_things.R;
import com.cheerslife.tv.pro_internet_things.R2;
import com.cheerslife.tv.pro_internet_things.subscriber.InternetThingsSubscriber;

import java.util.function.Consumer;
import java.util.stream.Stream;

import io.realm.Realm;
import io.realm.RealmResults;

public class InternetThingsViewModel extends AbsAndroidViewModel {
    private static final String TAG = "InternetThingsViewModel";
    private InternetThingsSubscriber subscriber;

    public InternetThingsViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
        SubscriberManager.getInstance().unsubscribe(subscriber);
    }

    @Override
    public void init(Context cx, Object... params) {
        subscriber = new InternetThingsSubscriber();
        SubscriberManager.getInstance().subscribe(subscriber);
    }

    public MutableLiveData<RealmResults<P_BindPatient>> patientData = new MutableLiveData<RealmResults<P_BindPatient>>() {
        @Override
        protected void onActive() {
            super.onActive();
            RealmResults<P_BindPatient> patients = Plat.getRealm().where(P_BindPatient.class).equalTo("isNew", true).findAll().sort("BedNo");
            setValue(patients);
        }
    };

    public void onCheckChanged(int checkedId) {
        int filterType = P_BindPatient.FILTER_ALL;
        if (checkedId == R.id.filter_all) {
            filterType = P_BindPatient.FILTER_ALL;

        } else if (checkedId == R.id.filter_temperature) {
            filterType = P_BindPatient.FILTER_TEMPERATURE;

        } else if (checkedId == R.id.filter_mattress) {
            filterType = P_BindPatient.FILTER_MATTRESS;

        } else if (checkedId == R.id.filter_infusion_monitor) {
            filterType = P_BindPatient.FILTER_INFUSION;

        } else if (checkedId == R.id.filter_vital_signs_monitor) {
            filterType = P_BindPatient.FILTER_VITAL_SIGNS;

        }
        int finalFilterType = filterType;
        Plat.getRealm().executeTransactionAsync(realm -> {
            Stream<P_BindPatient> stream = Plat.getRealm().where(P_BindPatient.class).equalTo("isNew", true).findAll().stream();
            if (stream == null) {
                Log.w(TAG, "onCheckChanged: the data is null");
                return;
            }
            stream.forEach(patient -> {
                patient.setFilterType(finalFilterType);
                realm.insertOrUpdate(patient);
            });
        }, () -> {
//            LogFile.saveLog(" 更新数据源 成功");
        }, error -> {
            LogFile.saveLog(" 更新数据源 失败 " + error,false);
        });
    }
}
