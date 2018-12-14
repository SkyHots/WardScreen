package com.cheerslife.lib_common.rabbit;

import android.util.Log;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class ReconnectHelper {

    private static final String TAG = "ReconnectHelper";
    private static List<Disposable> disposables = new ArrayList<>();

    private static boolean isPinging = false;

    private static int reconnect = 0;

    public static void reconnect() {
//        if (hasRegistered() && isConnected(context) && !isPinging) {
        if (!isPinging) {
            Log.w(TAG, "reconnect: " + reconnect);
            reconnect += 1;
            isPinging = true;
            isNetworkAvailable();
        }
    }

    private static void isNetworkAvailable() {
        Observable.interval(0, 10, TimeUnit.SECONDS)
//                .filter(aLong -> isAvailableByPing())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Long>() {
                    @Override
                    public void onSubscribe(Disposable d) {
                        removeAllDisposable();
                        disposables.add(d);
                    }

                    @Override
                    public void onNext(Long aLong) {
                        removeAllDisposable();
                        initRabbitMQ();
                        isPinging = false;
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    private static void removeAllDisposable() {
        Iterator<Disposable> iterator = disposables.iterator();
        while (iterator.hasNext()) {
            Disposable next = iterator.next();
            if (next != null && !next.isDisposed()) {
                next.dispose();
            }
            iterator.remove();
        }
    }

    private static void initRabbitMQ() {
        RabbitMQManager.getInstance().connectMQ();
    }
}
