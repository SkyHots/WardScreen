package com.cheerslife.tv.pro_nursing.cloud;

import android.util.Log;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.plat.Plat;
import com.cheerslife.services.AbsService;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.cheerslife.utils.Helper;

import java.util.List;

import retrofit2.Call;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class NurseCloudService extends AbsService {
    static private INurseClouder iNurseClouder;

    static public INurseClouder getInstance() {
        return iNurseClouder;
    }

    static public INurseClouder initRestfulApi() {
        iNurseClouder = Plat.restfulService.createApi(INurseClouder.class);
        return iNurseClouder;
    }

    static public void findNurseItem(NurseRequest.NurseItemReq request, Callback<List<NurseItem>> callback) {
        Call<NurseRespone.NurseItemRes> call = iNurseClouder.findNurseItem(request.officeID);
        call.enqueue(new RCRetrofitCallback<NurseRespone.NurseItemRes>(callback) {
            @Override
            public void afterSuccess(NurseRespone.NurseItemRes itemRes) {
                Helper.onSuccess(callback, itemRes.DATA);
            }
        });
    }

}
