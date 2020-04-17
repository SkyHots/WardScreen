package com.cheerslife.lib_common.io.clouds.callbacks;


import android.util.Log;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;

import java.net.ConnectException;

import retrofit2.Call;
import retrofit2.Response;


public class RCRetrofitCallback<T extends RCRespone> implements
        retrofit2.Callback<T> {
    private static final String TAG = RCRetrofitCallback.class.getSimpleName();
    Callback<?> callback;

    public RCRetrofitCallback(Callback<?> callback) {
        this.callback = callback;
    }

    /**
     * RC码正确时的处理 增加数据库支持
     */
    protected boolean afterSuccess(T result) {
        if (callback != null)
            callback.onSuccess(null);
        return true;
    }

    protected void afterSuccessInTransaction(T result) {
    }

    protected void afterTransaction(Throwable error) {
    }

    public static boolean startProfile(short[] num, VoidCallback callback) {
        voidCallback = callback;
        return true;
    }

    private static VoidCallback voidCallback;

    private static boolean isScheduleHttp() {
        return HttpRestCloudService.ModelHttp.IS_REFRESH;
    }


    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        boolean isScheduleHttp = isScheduleHttp();
        if (isScheduleHttp) {
            boolean isSuccess = response.isSuccessful();
            if (!isSuccess) {
                Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
                if (voidCallback != null)
                    voidCallback.onFailure(new Throwable(response.message()));
            } else {
                if (response.body() != null && response.body().CODE == 200) {
                    afterSuccessInTransaction(response.body());
                } else {
                    Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
                    if (voidCallback != null)
                        voidCallback.onFailure(new Throwable(response.message()));
                }
            }
        } else {
            boolean isSuccess = response.isSuccessful();
            if (!isSuccess) {
                Helper.onFailure(callback, ExceptionHelper.newRCException(response.code()));
            } else {
                if (response.body() != null && response.body().CODE == 200) {
                    if (Plat.IsContextInit) {
                        if (!afterSuccess(response.body())) {
                            afterSuccessInTransaction(response.body());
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
        Log.e("req_error_", "请求 onFailure " + (t != null ? t.getMessage() : "") + "   request: " + call.request().toString());
        LogFile.saveLog("请求 onFailure " + (t != null ? t.getMessage() : "") + "   request: " + call.request().toString(), true);
        RestfulService.printError(t);
        if (isScheduleHttp()) {
            if (voidCallback != null)
                voidCallback.onFailure(t);
        }

        if (t.getCause() instanceof ConnectException) {
            Helper.onFailure(callback, ExceptionHelper.newConnectException());
        } else {
            Helper.onFailure(callback, ExceptionHelper.newRestfulException(t.getMessage()));
        }
    }

}
