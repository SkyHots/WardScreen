package com.cheerslife.lib_common.io.clouds.callbacks;


import android.os.Looper;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;

import java.net.ConnectException;
import java.util.Timer;
import java.util.TimerTask;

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


    /**
     * RC码正确时的处理
     */
    protected void afterSuccess(T result) {
    }

    public static boolean startProfile(short num, VoidCallback callback) {
        if (INIT_NUM > 0)
            return false;
        INIT_NUM = num;
        voidCallback = callback;
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                if (INIT_NUM - init_num > 10) {
                    voidCallback.onFailure(null);
                    voidCallback = null;
                    init_num = 0;
                }
                INIT_NUM = -1;
            }
        }, Plat.BuildConfig.INIT_TIMEOUT);
        return true;
    }

    private static VoidCallback voidCallback;
    private static short INIT_NUM = -1;
    private static short init_num;

    private static void isComplete() {
        if (INIT_NUM <= 0)
            return;
        if (++init_num == INIT_NUM) {
            INIT_NUM = -1;
            if (voidCallback != null)
                voidCallback.onSuccess();
            voidCallback = null;
            init_num = 0;
        }
    }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        isComplete();
        if (response == null) {
            Helper.onFailure(callback, ExceptionHelper.newRestfulNullException());
            return;
        }
        boolean isSuccess = response.isSuccessful();
        if (!isSuccess) {
            Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
        } else {
            boolean t = response.body() != null;
            boolean f = response.body().CODE == 200;
            if (t && f)
                afterSuccess(response.body());
            else
                Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
        }
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        isComplete();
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
}
