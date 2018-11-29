package com.cheerslife.lib_common.io.clouds;


import android.os.SystemClock;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.patient.PatientRespone;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.services.AbsService;
import com.cheerslife.utils.VLog;
import com.google.common.collect.Lists;

import java.util.List;

import io.realm.ImportFlag;
import io.realm.Realm;
import io.realm.RealmObject;
import io.realm.RealmQuery;
import io.realm.RealmResults;
import retrofit2.Call;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public class HttpRestCloudService extends AbsService {
    static private IRestService iClouder;

    static public IRestService getInstance() {
        return iClouder;
    }

    static public IRestService initRestfulApi() {
        if (iClouder == null) {
            synchronized (HttpRestCloudService.class) {
                if (iClouder == null)
                    iClouder = Plat.restfulService.createApi(IRestService.class);
            }
        }
        return iClouder;
    }


    static public Call<PatientRespone.PatientsInfoRes> findPatients(RCRequest request, Callback<List<P_Patient>> callback) {

        Call<PatientRespone.PatientsInfoRes> call = iClouder.findAllPatientsInfo(request.officeID);
        call.enqueue(new RCRetrofitCallback<PatientRespone.PatientsInfoRes>(callback) {
            @Override
            public void afterSuccess(PatientRespone.PatientsInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                Plat.getRealm().executeTransactionAsync(realm -> {
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    for (P_Patient patient : itemRes.DATA)
                        patient.init(null);
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (LogLevel.LOG2) {
                        time = SystemClock.uptimeMillis() - time;
                        VLog.i("/Patient/FindPatientInfoByOffice 数据遍历时间 " + time);
                    }
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientInfoByOffice 成功数据库更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientInfoByOffice 失败数据库更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<PatientRespone.PatientSpendRes> findPatientCost(RCRequest request, Callback<List<P_PatientCost>> callback) {
        Call<PatientRespone.PatientSpendRes> call = iClouder.FindAllPatientsSpend(request.officeID);
        call.enqueue(new RCRetrofitCallback<PatientRespone.PatientSpendRes>(callback) {
            @Override
            public void afterSuccess(PatientRespone.PatientSpendRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                Plat.getRealm().executeTransactionAsync(realm -> {
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    for (P_PatientCost cost : itemRes.DATA) {
                        cost.init(null, request.officeID);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (LogLevel.LOG2) {
                        time = SystemClock.uptimeMillis() - time;
                        VLog.i("/Patient/QueryPatientSpend 数据遍历时间 " + time);
                    }
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/QueryPatientSpend 成功数据库更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/QueryPatientSpend 失败数据库更新  " + onError.toString());
                });

            }
        });
        return call;
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
