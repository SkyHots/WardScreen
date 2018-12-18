package com.cheerslife.tv.pro_internet_things.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.tv.pro_internet_things.subscriber.InternetThingsSubscriber;

import io.realm.RealmResults;

public class InternetThingsViewModel extends AbsAndroidViewModel {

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
            RealmResults<P_BindPatient> patients = Plat.getRealm().where(P_BindPatient.class).findAll().sort("BedNo");
            setValue(patients);
        }
    };
}
