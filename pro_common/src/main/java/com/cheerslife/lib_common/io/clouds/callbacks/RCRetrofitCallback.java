package com.cheerslife.lib_common.io.clouds.callbacks;


import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;
import com.cheerslife.utils.VLog;

import java.net.ConnectException;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.realm.Realm;
import io.realm.RealmModel;
import io.realm.RealmResults;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Response;


public class RCRetrofitCallback<T extends RCRespone> implements
        retrofit2.Callback<T> {

    Callback<?> callback;

    public RCRetrofitCallback(Callback<?> callback) {
        this.callback = callback;
    }

//    @Override
//    public void success(T result, RCRespone response) {
//
//    }

    static ExecutorService singleThreadPool = Executors.newSingleThreadExecutor();

    /**
     * RC码正确时的处理 增加数据库支持
     */
    protected void afterSuccess(T result, Realm realm) {
        if (callback != null)
            callback.onSuccess(null);
    }

    public static boolean startProfile(short[] num, VoidCallback callback) {
        if (INIT_NUM.get() != null)
            return false;
        INIT_NUM.set((short) num.length);
        voidCallback = callback;
        initRealm((short) num.length);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            short s1 = 0, s2 = 0;
            try {
                s1 = INIT_NUM.get();
                s2 = init_num.get();
            } catch (Exception e) {
            }
            if ((s1 - s2) > 10) {
                voidCallback.onFailure(null);
                voidCallback = null;
            }
            init_num.remove();
            INIT_NUM.remove();
        }, Plat.BuildConfig.HTTP_TIMEOUT);
        return true;
    }

    private static boolean isMonitoring() {
        if (INIT_NUM.get() == null || isScheduleHttp())
            return false;
        short num = 0;
        try {
            num = init_num.get();
        } catch (NullPointerException e) {
        }
        init_num.set(++num);
        if (Objects.equals(init_num.get(), INIT_NUM.get())) {
            INIT_NUM.remove();
            init_num.remove();
            if (voidCallback != null)
                voidCallback.onSuccess();
            voidCallback = null;
        }
        return true;
    }

    private static VoidCallback voidCallback;
    private static final ThreadLocal<Short> INIT_NUM = new ThreadLocal<Short>();
    private static final ThreadLocal<Short> init_num = new ThreadLocal<Short>();

    private static boolean isScheduleHttp() {
        return false;
    }


    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        boolean isMonitor = isMonitoring();
        Request request = call.request();
        VLog.i("20181224", request.toString());
        if (isMonitor) {
            boolean isSuccess = response.isSuccessful();
            if (!isSuccess) {
                Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            } else {
                if (response.body() != null && response.body().CODE == 200) {
                    singleThreadPool.execute(() -> {
                        //boolean inTran = ;
                        if (!mRealm.isInTransaction())
                            mRealm.beginTransaction();
                        afterSuccess(response.body(), mRealm);
                    });
                } else
                    Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            }
            endTrsaction();
        } else {
            if (response == null) {
                Helper.onFailure(callback, ExceptionHelper.newRestfulNullException());
                return;
            }
            boolean isSuccess = response.isSuccessful();
            if (!isSuccess) {
                Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            } else {
                if (response.body() != null && response.body().CODE == 200)
                    afterSuccess(response.body(), null);
                else
                    Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            }
        }

    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        boolean isMonitor = isMonitoring();
        if (isMonitor) {
            endTrsaction();
        }
        if (t == null) {
            Helper.onFailure(callback, ExceptionHelper.newRestfulNullException());
            return;
        }
        RestfulService.printError(t);

        if (t.getCause() instanceof ConnectException) {
            Helper.onFailure(callback, ExceptionHelper.newConnectException());
        } else {
            Helper.onFailure(callback,
                    ExceptionHelper.newRestfulException(t.getMessage()));
        }

//        if (e.getCause() instanceof ConnectException) {
//            Helper.onFailure(callback, ExceptionHelper.newConnectException());
//        } else {
//            Helper.onFailure(callback,
//                    ExceptionHelper.newRestfulException(e.getMessage()));
//        }
    }

    static Realm mRealm;

    private static void initRealm(short num) {
        singleThreadPool.execute(() -> {
            if (mRealm == null) {
                synchronized (Plat.class) {
                    if (mRealm == null)
                        mRealm = Realm.getDefaultInstance();
                }
            }
            INIT_NUM.set(num);
        });
    }

    private void endTrsaction() {
        singleThreadPool.execute(() -> {
            //boolean inTran = ;
            if (!mRealm.isInTransaction())
                mRealm.beginTransaction();
            short num = 0;
            try {
                num = init_num.get();
            } catch (NullPointerException e) {
            }
            init_num.set(++num);
            if (Objects.equals(init_num.get(), INIT_NUM.get())) {
                mRealm.commitTransaction();
                init_num.remove();
                INIT_NUM.remove();
            }

        });
    }


}
