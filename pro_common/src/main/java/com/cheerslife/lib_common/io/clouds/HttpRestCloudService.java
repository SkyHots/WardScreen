package com.cheerslife.lib_common.io.clouds;


import android.content.Context;
import android.os.SystemClock;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.patient.PatientRespone;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.services.AbsService;
import com.cheerslife.utils.VLog;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

import io.realm.ImportFlag;
import io.realm.Realm;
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


    static public Call<RCRespone.BedInfo> findBedFileAll(RCRequest request, Callback<List<P_Bed>> callback) {

        Call<RCRespone.BedInfo> call = iClouder.FindBedFileAll(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedInfo>(callback) {
            @Override
            public void afterSuccess(RCRespone.BedInfo itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                Plat.getRealm().executeTransactionAsync(realm -> {
                    for (P_Bed bed : itemRes.DATA)
                        bed.init(null);
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/ScreenBase/FindBedFileAll 成功数据库更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/ScreenBase/FindBedFileAll 失败数据库更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.PatientsInfoRes> findPatients(RCRequest request, Callback<List<P_Patient>> callback) {

        Call<RCRespone.PatientsInfoRes> call = iClouder.FindAllPatientsInfo(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientsInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientsInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                Plat.getRealm().executeTransactionAsync(realm -> {
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    for (P_Patient patient : itemRes.DATA) {
                        patient.init(null);
                    }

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

    static public Call<RCRespone.PatientEventRes> findAllPatientsEvent(RCRequest request, Callback<List<P_PatientCost>> callback) {
        Call<RCRespone.PatientEventRes> call = iClouder.FindAllPatientsEvent(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientEventRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientEventRes itemRes) {
                if (LogLevel.LOG2)
                    VLog.i("/Patient/FindPatientEventRecordByOffice 开始插入数据库 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    for (P_PatientEvent event : itemRes.DATA) {
                        event.init(null, request.officeID);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (LogLevel.LOG2) {
                        time = SystemClock.uptimeMillis() - time;
                        VLog.i("/Patient/FindPatientEventRecordByOffice 数据遍历时间 " + time);
                    }
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientEventRecordByOffice 成功数据库更新成功 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientEventRecordByOffice 失败数据库更新  " + onError.toString());
                });

            }
        });
        return call;
    }


    static public Call<RCRespone.PatientSpendRes> findPatientCost(RCRequest request, Callback<List<P_PatientCost>> callback) {
        Call<RCRespone.PatientSpendRes> call = iClouder.FindAllPatientsSpend(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientSpendRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientSpendRes itemRes) {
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

    static public Call<RCRespone.ConfigInfo> GetConfigInfo(Callback<List<P_PatientCost>> callback) {
        Call<RCRespone.ConfigInfo> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfo>(callback) {
            @Override
            public void afterSuccess(RCRespone.ConfigInfo itemRes) {
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    list.add(p_colorConfig);
                    p_colorConfig.init(null, entry.getKey());
                }
                if (LogLevel.LOG2)
                    VLog.i("/ColorConfig/FindColorConfigAll 开始插入数据库 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ColorConfig/FindColorConfigAll 成功插入完数据库 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ColorConfig/FindColorConfigAll 失败数据库更新  " + onError.toString());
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
