package com.cheerslife.lib_common.io.clouds.callbacks;


import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;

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
    private static final String TAG = RCRetrofitCallback.class.getSimpleName();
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
    protected boolean afterSuccess(T result) {
        if (callback != null)
            callback.onSuccess(null);
        return true;
    }

    protected void afterSuccessInTransaction(T result, Realm realm) {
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
                if (voidCallback != null)
                    voidCallback.onFailure(null);
                voidCallback = null;
            }
            init_num.remove();
            INIT_NUM.remove();
        }, Plat.PlatConfig.HTTP_TIMEOUT);
        return true;
    }

    private static boolean isMonitoring(Request request) {
        if (INIT_NUM.get() == null || !isScheduleHttp(request))
            return false;
        if(request.url().toString().contains("FindPatientInfoByOffice")){
            Log.i("20190319","FindPatientInfoByOffice    init_num.get() :"+init_num.get()
            +" INIT_NUM.get() "+INIT_NUM.get());
        }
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
    public static final ThreadLocal<Short> INIT_NUM = new ThreadLocal<Short>();
    private static final ThreadLocal<Short> init_num = new ThreadLocal<Short>();

    private static boolean isScheduleHttp(Request req) {
//        RestfulService.Init_Request_Url
        String url = req.url().toString();
        Log.i("20190319","RestfulService.Init_Request_Url.size()::"+RestfulService.Init_Request_Url.size()+"");
        if(url.contains("FindPatientInfoByOffice")){
            Log.i("20190319","FindPatientInfoByOffice    comeing");
        }
        if (RestfulService.Init_Request_Url.containsKey(url)) {
            if(url.contains("FindPatientInfoByOffice")){
                Log.i("20190319","FindPatientInfoByOffice    RestfulService.Init_Request_Url.containsKey(FindPatientInfoByOffice)");
            }
            if (!RestfulService.Init_Request_Url.get(url)) {
                if(url.contains("FindPatientInfoByOffice")){
                    Log.i("20190319","FindPatientInfoByOffice    RestfulService.Init_Request_Url.get(url) "+RestfulService.Init_Request_Url.get(url));
                }
                RestfulService.Init_Request_Url.put(url, true);
                if (LogLevel.LOG2)
                    VLog.i("20181224", url + "-------------------");
                return true;
            }
        }
        return false;
    }


    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        Request request = call.request();
        boolean isMonitor = isMonitoring(request);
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
                        afterSuccessInTransaction(response.body(), mRealm);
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
                if (response.body() != null && response.body().CODE == 200) {
                    if (Plat.IsContextInit) {
                        if (!afterSuccess(response.body())) {
                            Log.i("20190116147", "executeTransactionAsync");
                            Plat.getRealm().executeTransactionAsync(realm -> {
                                afterSuccessInTransaction(response.body(), realm);
                            }, () -> {
                                Log.i("20190116147", "succe");
//                                LogFile.saveLog("保存数据源 成功");
                                if (LogLevel.LOG3)
                                    LogFile.saveLog("保存数据源成功 " + request.toString(), false);
                            }, error -> {
                                Log.i("20190116147", "fail");
                                LogFile.saveLog("保存数据源失败 " + (error != null ? error.getMessage() : ""), true);
                            });
                        }
                    } else
                        afterSuccess(response.body());

                } else
                    Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            }
        }

    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        LogFile.saveLog("请求 onFailure " + (t != null ? t.getMessage() : "") + "   request: " + call.request().toString(), true);
        boolean isMonitor = isMonitoring(call.request());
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
                try {
                    mRealm.commitTransaction();
                    if (LogLevel.LOG3)
                        LogFile.saveLog("endTrsaction保存数据源成功 ", false);
                } catch (Throwable e) {
                    if (LogLevel.LOG1)
                        VLog.e(TAG, e == null ? "commitTransaction error error " : e.getMessage());
                    LogFile.saveLog("每次刷新保存数据源异常 " + (e != null ? e.getMessage() : ""), true);
                    if (mRealm.isInTransaction()) {
                        mRealm.cancelTransaction();
                    } else {
                        LogFile.saveLog("Could not cancel transaction, not currently in a transaction.", true);
                    }
                }
                init_num.remove();
                INIT_NUM.remove();
                EventUtils.postEvent(new Event.HttpRefreshEvent());
            }

        });
    }


}
