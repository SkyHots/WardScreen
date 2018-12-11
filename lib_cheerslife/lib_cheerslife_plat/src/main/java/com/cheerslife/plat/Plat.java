package com.cheerslife.plat;

import android.app.Application;
import android.graphics.Typeface;

import com.cheerslife.LogLevel;
import com.cheerslife.RootPlat;
import com.cheerslife.plat.dao.Test;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.VLog;

import io.realm.Realm;
import io.realm.RealmConfiguration;
import io.realm.RealmQuery;
import io.realm.RealmResults;


/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public abstract class Plat extends RootPlat {
    static private ServerOpt serverOpt = new ServerOpt();
    static public RestfulService restfulService;
    static public String OFFICEID = "O000000003";
    //    public static final String DEFAULT_HOST = "192.168.200.144";
    public static final String DEFAULT_HOST = "192.168.2.250";
    public static final String DEFAULT_PORT = "900";

    static public void init(Application app) {
        iconTypeFace = Typeface.createFromAsset(app.getAssets(), "fonts/icomoon.ttf");

        ContextIniter.init(app);
        Realm.init(app);
        RealmConfiguration realmConfig = new RealmConfiguration
                .Builder().deleteRealmIfMigrationNeeded()
                .build();
        Realm.setDefaultConfiguration(realmConfig);
        restfulService = RestfulService.getInstance();
        RestfulService.getInstance().setDefaultHost(
                serverOpt.getRestfulBaseUrl());
    }

    public static Realm getRealm() {
        if (mRealm == null) {
            synchronized (Plat.class) {
                if (mRealm == null)
                    mRealm = Realm.getDefaultInstance();

            }
        }
        return mRealm;
    }

    static Realm mRealm;

    static public void dispose() {
        if (mRealm != null) {
            mRealm.removeAllChangeListeners();
            mRealm.close();
        }
    }

}
