package com.cheerslife.tv.pro_internet_things.subscriber;

import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.utils.JsonUtils;

public class InternetThingsSubscriber implements IDelegateSubscriber<P_BindPatient> {
    private static final String TAG = "InternetThingsSubscribe";

    @Override
    public boolean isAvailable(String message) {
        try {
            JsonUtils.json2Pojo(message, P_BindPatient.class);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public void dispatch(P_BindPatient entity) {
        if (entity == null) {
            Log.w(TAG, "dispatch: the entity is null, return");
            return;
        }
        Plat.getRealm().executeTransactionAsync(realm -> realm.insertOrUpdate(entity),()->{
            Log.w(TAG, "dispatch: the entity is suceess");
            LogFile.saveLog(" 更新数据源 成功",false);
        },error -> {
            Log.w(TAG, "dispatch: the entity is fail");
            LogFile.saveLog(" 更新数据源 失败",false);
        });
    }

    @Override
    public P_BindPatient format(String message) {
        try {
            return JsonUtils.json2Pojo(message, P_BindPatient.class);
        } catch (Exception e) {
            Log.w(TAG, "format: error, return empty list");
            return null;
        }
    }

}
