package com.cheerslife.lib_common.io.clouds;


import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.support.annotation.NonNull;
import android.util.Log;
import android.widget.Toast;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.Manage;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorDoctor;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.plat.pojos.own.door.P_DoorNurse;
import com.cheerslife.plat.pojos.own.door.P_PatientInfo;
import com.cheerslife.plat.pojos.own.internet_things.P_BindPatient;
import com.cheerslife.plat.pojos.own.nurse.P_NurseDocRelationBed;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NursePosAndLevel;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempInfoRes;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.other.P_Receipt;
import com.cheerslife.plat.pojos.own.other.P_TelPhone;
import com.cheerslife.plat.pojos.own.patient.P_Advice;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.patient.P_PatientItemRecord;
import com.cheerslife.plat.pojos.own.patient.P_PatientRecord;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityBedRelation;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityGroup;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.cheerslife.plat.pojos.own.schedule.P_SchedulingInfo;
import com.cheerslife.plat.pojos.own.schedule.P_WeekSchedule;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.services.AbsService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.realm.ImportFlag;
import io.realm.Realm;
import io.realm.RealmModel;
import io.realm.RealmObject;
import io.realm.RealmResults;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.http.Query;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public class HttpRestCloudService extends AbsService {
    @Override
    public void dispose() {
        super.dispose();
    }

    static private IRestService iClouder;

    static public IRestService getInstance() {
        return iClouder;
    }

    //     static public IRestService initRestfulApi(String host) {
//        return Plat.restfulService.createApi(host,IRestService.class);
//    }
    static public IRestService initRestfulApi() {
        iClouder = Plat.restfulService.createApi(IRestService.class);
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), "");
        Call<RCRespone.ServerTimeRes> call = iClouder.GetLargeScreenBaseConfig(body);
        call.enqueue(new RCRetrofitCallback<RCRespone.ServerTimeRes>(null) {
            @Override
            protected boolean afterSuccess(RCRespone.ServerTimeRes result) {
                try {
                    if (result.DATA != null) {
                        long serverTime = (int) result.DATA.get("ServerTime");
                        long time = serverTime * 1000;
                        Manage.doSetLocalTime(Plat.app, time);
                    }
                } catch (Exception e) {
                }
                return super.afterSuccess(result);
            }
        });

        return iClouder;
    }

    /**
     * 手动调用
     */
    synchronized static public Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames(Callback<List<P_Hospital>> callback) {//?
        Call<RCRespone.OfficeNamesInfoRes> call = iClouder.FindOfficeNames();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeNamesInfoRes>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.OfficeNamesInfoRes result) {
                List<P_Hospital> hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        hospital.stream().forEach(ac -> {
                            ac.init(null);
                        });
                        callback.onSuccess(hospital.stream().filter(P_Hospital::isNew).collect(Collectors.toList()));
                    } else {
                        for (P_Hospital hospital1 : hospital) {
                            hospital1.init(null);
                        }
                        for (Iterator<P_Hospital> ite = hospital.iterator(); ite.hasNext(); ) {
                            P_Hospital hospital1 = ite.next();
                            if (!hospital1.isNew())
                                ite.remove();
                        }
                        callback.onSuccess(hospital);
                    }
                }
                return true;
            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.WardNamesInfoRes> FindWardNames(String officeID, Callback<List<P_Ward>> callback) {//?
        Call<RCRespone.WardNamesInfoRes> call = iClouder.FindWardNames(officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.WardNamesInfoRes>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.WardNamesInfoRes result) {
                List<P_Ward> wards = result.DATA;
                if (wards == null)
                    callback.onFailure(null);
                else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        wards.stream().forEach(ac -> {
                            ac.init(null);
                        });
                        callback.onSuccess(wards.stream().filter(P_Ward::isNew).collect(Collectors.toList()));
                    } else {
                        for (P_Ward hospital1 : wards) {
                            hospital1.init(null);
                        }
                        for (Iterator<P_Ward> ite = wards.iterator(); ite.hasNext(); ) {
                            P_Ward ward = ite.next();
                            if (!ward.isNew())
                                ite.remove();
                        }
                        callback.onSuccess(wards);
                    }

                }
                return true;
            }
        });
        return call;
    }

    /*************以下是定时刷新使用***********/

    static Call<RCRespone.ConfigInfoRes> GetConfigInfo(Callback<List<P_ColorConfig>> callback) {
        Call<RCRespone.ConfigInfoRes> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.ConfigInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_ColorConfig.class);
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    list.add(p_colorConfig);
                    p_colorConfig.init(null, entry.getKey());
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.DoorWayBedNoListInfoRes> FindDoorwayScreenBedNoList(Callback<List<P_DoorBed>> callback) {
        Call<RCRespone.DoorWayBedNoListInfoRes> call = iClouder.FindDoorwayScreenBedNoList(Plat.OFFICEID, Plat.WARDID);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoListInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.DoorWayBedNoListInfoRes result, Realm realm) {
                doFalseAllRealm(realm, P_DoorBed.class);
                doFalseAllRealm(realm, P_DoorNurse.class);
                doFalseAllRealm(realm, P_DoorDoctor.class);
                doFalseAllRealm(realm, P_PatientInfo.class);
                if (result == null || result.DATA == null)
                    return;
                for (P_DoorBed doorBed : result.DATA) {
                    doorBed.init(null);
                }
                realm.copyToRealmOrUpdate(result.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(Callback<List<P_FindOfficeConfig>> callback) {
        Call<RCRespone.GetOfficeConfigRes> call = iClouder.FindOffice_ConfigByOfficeID(Plat.OFFICEID);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetOfficeConfigRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetOfficeConfigRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_FindOfficeConfig.class);
                List<P_FindOfficeConfig> list = itemRes.DATA;
                for (P_FindOfficeConfig entry : list) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.GetIntroInfoRes> GetDisplayUrl(String screenType, String displayType, Callback<List<P_DoorIntro>> callback) {
        Call<RCRespone.GetIntroInfoRes> call = iClouder.GetDisplayUrl(screenType, displayType);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetIntroInfoRes itemRes, Realm realm) {
                if (itemRes.DATA != null) {
                    for (P_DoorIntro entry : itemRes.DATA) {
                        entry.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }
            }
        });
        return call;
    }

    /***数据源刷新+其他手动刷新*/


    public static Set<Class> allRealmPojos = Sets.newHashSet();

    public static <T extends RealmModel> void doFalseAllRealm(Realm realm, Class<T> clazz) {
        allRealmPojos.add(clazz);
        RealmResults<T> realmResults = realm.where(clazz).findAll();
        realmResults.setBoolean("isNew", false);
    }

    static int HTTP_REQUEST_TIMES = Integer.MIN_VALUE;//请求次数

    public static class ModelHttp {
        public static void refresh() {
            boolean startProfile;
            if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE) {
                startProfile = RCRetrofitCallback.startProfile(new short[8], new VoidCallback() {
                    @Override
                    public void onSuccess() {
                        if (LogLevel.LOG2)
                            VLog.i(Plat.PlatConfig.INIT_TAG, "------》onSuccess 基础网络请求成功 onSuccess");
                        EventUtils.postEvent(new Event.AppInitErrorEvent(true));

                    }

                    @Override
                    public void onFailure(Throwable t) {
                        if (LogLevel.LOG2)
                            VLog.i(Plat.PlatConfig.INIT_TAG, "------》onFailure 基础网络请求失败 onFailure");
                        EventUtils.postEvent(new Event.AppInitErrorEvent(false));
                    }
                });
            } else {
                startProfile = RCRetrofitCallback.startProfile(new short[8], null);
            }
            HTTP_REQUEST_TIMES++;
            if (LogLevel.LOG2)
                VLog.i(Plat.PlatConfig.INIT_TAG, "------》 基础网络请求更新请求  " + startProfile);
            if (!startProfile)
                return;
            synchronized (HttpRestCloudService.class) {
                RestfulService.Init_Request_Url.put("isALL", false);
                for (String url : RestfulService.Init_Request_Url.keySet()) {
                    RestfulService.Init_Request_Url.put(url, false);
                }
                RCRequest request = new RCRequest(Plat.OFFICEID);
                HttpRestCloudService.GetConfigInfo(null);
                HttpRestCloudService.FindDoorwayScreenBedNoList(null);
                HttpRestCloudService.FindOffice_ConfigByOfficeID(null);
                HttpRestCloudService.GetDisplayUrl("Doorway", "0", null);
                HttpRestCloudService.GetDisplayUrl("Doorway", "1", null);
                HttpRestCloudService.GetDisplayUrl("Doorway", "2", null);
                HttpRestCloudService.GetDisplayUrl("Doorway", "3", null);
                HttpRestCloudService.GetDisplayUrl("Doorway", "4", null);
                while (true) {
                    if (RestfulService.Init_Request_Url.size() > 9) {
                        ToastUtils.showShort(new String("刷新出现错误呀 " + RestfulService.Init_Request_Url.size()));
                    }
                    if (RestfulService.Init_Request_Url.size() >= 9) {
                        ToastUtils.showShort(new String("刷新==22  " + RestfulService.Init_Request_Url.size()));
                        RestfulService.Init_Request_Url.put("isALL", true);
                        break;
                    }
                }
            }

        }


    }
}
