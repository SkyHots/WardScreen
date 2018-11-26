package com.cheerslife.lib_common.io.clouds.callbacks;

import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.plat.exceptions.ExceptionHelper;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.Helper;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import java.net.ConnectException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;


public class RCRetrofitCallbackWithVoid<T extends RCRespone> implements
		Callback<T> {


	VoidCallback callback;

	public RCRetrofitCallbackWithVoid(VoidCallback callback) {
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
			afterSuccess(response.body());
		}
	}

	@Override
	public void onFailure(Call<T> call, Throwable t) {
		if (t == null){
			Helper.onFailure(callback, ExceptionHelper.newConnectException());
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
