package com.cheerslife.lib_common.io.clouds.callbacks;


import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;

import java.net.ConnectException;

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


    @Override
    public void onResponse(Call<T> call, Response<T> response) {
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
