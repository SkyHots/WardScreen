package com.cheerslife.plat.service;

import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.ComCallback;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import io.realm.Realm;
import io.realm.RealmConfiguration;

/**
 * Author:rent
 * date:2019/6/27
 * des:
 */
public class PlatExecutorService {
    static ExecutorService singleThreadExecutor;
    static Realm mRealm;

    public static ExecutorService newSingleThreadExecutor() {
        if (singleThreadExecutor == null) {
            synchronized (PlatExecutorService.class) {
                if (singleThreadExecutor == null) {
                    singleThreadExecutor = Executors.newSingleThreadExecutor();
                    Future future = singleThreadExecutor.submit(() -> {
                        if (mRealm == null) {
                            synchronized (singleThreadExecutor.getClass()) {
                                if (mRealm == null)
                                    try {
                                        Log.i("EventDataObserver", "Thread.currentThread()  " +
                                                ";" + Thread.currentThread().getName());
                                        Realm.init(Plat.app);
                                        RealmConfiguration realmConfig = new RealmConfiguration
                                                .Builder().deleteRealmIfMigrationNeeded().schemaVersion(1)
                                                .build();
                                        mRealm = Realm.getInstance(realmConfig);
                                    } catch (Exception e) {
                                        Log.i("EventDataObserver", "mRealm = Realm.getDefaultInstance(); "
                                                + e.getMessage());
                                    }
                            }
                        }
                    });
                    try {
                        if (future.get() == null) {
                            Log.i("EventDataObserver", "bg mRealm init successful");
                        }
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return singleThreadExecutor;
    }


    public static void executeRealm(ComCallback<Realm> callback) {
        newSingleThreadExecutor().execute(() -> callback.onComplete(mRealm));
    }

    public static void close() {
        if (singleThreadExecutor != null && !singleThreadExecutor.isShutdown()) {
            singleThreadExecutor.shutdown();
            mRealm.close();
        }
    }

}
