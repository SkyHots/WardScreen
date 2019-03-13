package com.cheerslife.lib_common.io.clouds;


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

    synchronized static public Call<RCRespone.HospitalNameInfoRes> GetHospitalName(Callback<P_Hospital> callback) {//?
        Call<RCRespone.HospitalNameInfoRes> call = iClouder.GetHospitalName();
        call.enqueue(new RCRetrofitCallback<RCRespone.HospitalNameInfoRes>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.HospitalNameInfoRes result) {
                P_Hospital hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else
                    callback.onSuccess(hospital);
                return true;
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames(Callback<List<P_Hospital>> callback) {//?
        Call<RCRespone.OfficeNamesInfoRes> call = iClouder.FindOfficeNames();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeNamesInfoRes>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.OfficeNamesInfoRes result) {
                List<P_Hospital> hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else {
                    hospital.stream().forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(hospital.stream().filter(P_Hospital::isNew).collect(Collectors.toList()));
                }
                return true;
            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.DocAdviceInfoRes> QueryMedordByInhosId(String inhosid, int inhosTimes
            , String methodType, Callback<List<P_Advice>> callback) {//?
        Call<RCRespone.DocAdviceInfoRes> call = iClouder.QueryMedordByInhosId(inhosid, inhosTimes, Plat.OFFICEID, methodType);
        call.enqueue(new RCRetrofitCallback<RCRespone.DocAdviceInfoRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.DocAdviceInfoRes itemRes) {
                if (itemRes.DATA != null)
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });

                if (callback != null)
                    callback.onSuccess(itemRes.DATA.stream().filter(P_Advice::isNew).collect(Collectors.toList()));
                return true;
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.NurseTempItemInfoRes> findConditionsItemSetByItemId(String officeID, String itemID, Callback<List<P_NurseTempItem>> callback) {//?
        Call<RCRespone.NurseTempItemInfoRes> call = iClouder.FindConditionsItemSetByItemId(officeID, itemID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemInfoRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.NurseTempItemInfoRes itemRes) {
                if (callback != null) {
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_NurseTempItem::isNew).collect(Collectors.toList()));
                }
                return false;
            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.NurseTempItemInfoRes result, Realm realm) {
//                doFalseAllRealm(realm, P_NurseTempItem.class);
                for (P_NurseTempItem entry : result.DATA) {
                    entry.init(null);
                    realm.copyToRealmOrUpdate(entry, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.NurseTempItemConditionInfoRes> findRecordsByConditionId(String officeID, String FrequencyID, Callback<List<P_NurseTempItemCondition>> callback) {//?
        Call<RCRespone.NurseTempItemConditionInfoRes> call = iClouder.FindRecordsByConditionId(officeID, FrequencyID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemConditionInfoRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.NurseTempItemConditionInfoRes itemRes) {
                if (callback != null) {
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_NurseTempItemCondition::isNew).collect(Collectors.toList()));
                }
                return false;
            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.NurseTempItemConditionInfoRes itemRes, Realm realm) {
//                doFalseAllRealm(realm, P_NurseTempItemCondition.class);
                for (P_NurseTempItemCondition entry : itemRes.DATA) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.FindSignsDetailRecordRes> FindSignsDetailRecordRes(String inhosid, int inhostimes, Callback<List<P_NurseTempInfoRes>> callback) {
        Call<RCRespone.FindSignsDetailRecordRes> call = iClouder.FindSignsDetailRecordRes(inhosid, inhostimes, -2);
        call.enqueue(new RCRetrofitCallback<RCRespone.FindSignsDetailRecordRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.FindSignsDetailRecordRes itemRes) {
                if (callback != null) {
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_NurseTempInfoRes::isNew).collect(Collectors.toList()));
                }
                return false;
            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.FindSignsDetailRecordRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseTempInfoRes.class);
                for (P_NurseTempInfoRes entry : itemRes.DATA) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;

    }


    synchronized static public Call<RCRespone.PatientAllSignDetailRecordInfoRes> GetAllSignsDetailRecord(String officeid, String inhosid
            , String StartTime, Callback<List<P_PatientRecord>> callback) {//?
        Call<RCRespone.PatientAllSignDetailRecordInfoRes> call = iClouder.GetAllSignsDetailRecord(officeid, inhosid, StartTime);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientAllSignDetailRecordInfoRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.PatientAllSignDetailRecordInfoRes itemRes) {
                RCRespone.PatientAllSignDetailRecordInfoRes.Sub data = itemRes.DATA;
                if (callback != null && data.Table != null) {
                    data.Table.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(data.Table.stream().
                            filter(P_PatientRecord::isNew).collect(Collectors.toList()));
                } else
                    callback.onFailure(null);
                return true;
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.FindSchedulingRecordVMs> FindSchedulingRecordVMs(short queryType, Callback<List<P_WeekSchedule>> callback, @NonNull String startDateTime, @NonNull String endDateTime) {
        Call<RCRespone.FindSchedulingRecordVMs> call = iClouder.FindSchedulingRecordVMs(Plat.OFFICEID, queryType, startDateTime, endDateTime);
        call.enqueue(new RCRetrofitCallback<RCRespone.FindSchedulingRecordVMs>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.FindSchedulingRecordVMs itemRes) {
                if (itemRes.DATA != null) {
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_WeekSchedule::isNew).collect(Collectors.toList()));
                } else
                    callback.onFailure(null);
                return true;
            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.NursePlanThreeSchedule> findNurseBedByOffice(RCRequest.NurseThreePlanRequest request,
                                                                                           Callback<List<P_ThreePlanSchedule>> callback) {//?

        Call<RCRespone.NursePlanThreeSchedule> call = iClouder.FindSchdulingByDate(request.officeID,
                request.userid, TimeUtils.SDF_DATE.format(request.startTime), TimeUtils.SDF_DATE.format(request.endTime));
        call.enqueue(new RCRetrofitCallback<RCRespone.NursePlanThreeSchedule>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.NursePlanThreeSchedule itemRes) {
                if (itemRes.DATA != null && itemRes.DATA.size() > 0) {
                    itemRes.DATA.forEach(P_ThreePlanSchedule::init);
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_ThreePlanSchedule::isNew).collect(Collectors.toList()));
                } else
                    callback.onFailure(new Throwable("数据为空"));
                return true;
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone> InsertTransBedRecord(RCRequest.BedExchangeRequest request, Callback callback) throws Exception {
//        String string = JsonUtils.pojo2Json(request);
//        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), string);
        String json = JsonUtils.pojo2Json(request);
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Call<RCRespone> call = iClouder.InsertTransBedRecord(body);
        call.enqueue(new RCRetrofitCallback<>(callback));
        return call;
    }

    synchronized static public Call<RCRespone> DeleteTransBedRecord(RCRequest.BedExchangeRequest request, Callback callback) throws Exception {
        String string = JsonUtils.pojo2Json(request);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), string);
        Call<RCRespone> call = iClouder.DeleteTransBedRecord(requestBody);
        call.enqueue(new RCRetrofitCallback<>(callback));
        return call;
    }

    synchronized static public Call<RCRespone> insertMemorandum(P_Note note, Callback callback) {
        try {
            String json = JsonUtils.pojo2Json(note);
            Map map = JsonUtils.jsonStrToMap(json);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            map.put("StartTime", sdf.format(note.getStartTime()));
            map.put("EndTime", "2049-12-12");
            json = JsonUtils.mapToJson(map);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.InsertMemorandum(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            if (callback != null)
                callback.onFailure(null);
        } finally {
            return null;
        }
    }

    synchronized static public Call<RCRespone> InsertReceiptRecord(P_Receipt receipt, Callback callback) {
        try {
            String json = JsonUtils.pojo2Json(receipt);
            Map map = JsonUtils.jsonStrToMap(json);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            map.put("LendDate", TimeUtils.SDF_DEFAULT.format(TimeUtils.getNowTime()));
            map.put("CreateTime", TimeUtils.SDF_DEFAULT.format(TimeUtils.getNowTime()));
            json = JsonUtils.mapToJson(map);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.InsertReceiptRecord(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            if (callback != null)
                callback.onFailure(null);
        } finally {
            return null;
        }
    }


    synchronized static public Call<RCRespone> UpdateReceiptRecord(P_Receipt receipt, Callback callback) {
        try {
            String json = JsonUtils.pojo2Json(receipt);
            Map map = JsonUtils.jsonStrToMap(json);
            json = JsonUtils.mapToJson(map);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.UpdateReceiptRecord(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            if (callback != null)
                callback.onFailure(null);
        } finally {
            return null;
        }
    }

    synchronized static public Call<RCRespone> updateMemorandum(P_Note note, Callback callback) {//?
        try {
            String json = JsonUtils.pojo2Json(note);
            Map map = JsonUtils.jsonStrToMap(json);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            map.put("StartTime", sdf.format(new Date()));
            map.put("EndTime", "2049-12-12");
            json = JsonUtils.mapToJson(map);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.UpdateMemorandum(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            if (callback != null)
                callback.onFailure(null);
        } finally {
            return null;
        }
    }

    synchronized static public Call<RCRespone> deleteMemorandum(String entityId, Callback callback) {//?
        try {
            String json = JsonUtils.pojo2Json(entityId);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.DeleteMemorandum(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            if (callback != null)
                callback.onFailure(null);
        } finally {
            return null;
        }
    }

    synchronized static public Call<RCRespone.SchedulingInfoRes> findSchedilingInfoRecordByDateOfficed(RCRequest request, String date, Callback<List<P_SchedulingInfo>> callback) {
        String queryDate = date;
        if (StringUtils.isBlank(date))
            queryDate = TimeUtils.getNowTimeToString(TimeUtils.SDF_DATE);
        Call<RCRespone.SchedulingInfoRes> call = iClouder.FindSchedilingInfoRecordByDateOfficeID(request.officeID, queryDate);
        call.enqueue(new RCRetrofitCallback<RCRespone.SchedulingInfoRes>(callback) {
            @Override
            public boolean afterSuccess(RCRespone.SchedulingInfoRes itemRes) {
                if (callback != null) {
                    itemRes.DATA.forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream()
                            .filter(P_SchedulingInfo::isNew).collect(Collectors.toList()));
                }
                return true;
            }
        });
        return call;
    }


    synchronized public static void likeEduLesson(String eduId, Callback callback) {//?
        String json = "\"" + eduId + "\"";
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Call<RCRespone.LikeEduLesson> call = iClouder.likeEduLesson(body);
        call.enqueue(new retrofit2.Callback<RCRespone.LikeEduLesson>() {

            @Override
            public void onResponse(Call<RCRespone.LikeEduLesson> call, Response<RCRespone.LikeEduLesson> response) {
                VLog.i("like " + eduId + " success");
                if (callback != null)
                    callback.onSuccess(new Object());
                RCRequest request = new RCRequest(Plat.OFFICEID);
                HttpRestCloudService.findAllEducation(request, null);
            }

            @Override
            public void onFailure(Call<RCRespone.LikeEduLesson> call, Throwable t) {
                VLog.i("like " + eduId + " error");
                callback.onFailure(null);
            }
        });
    }

    synchronized public static void InsertReturnExeID(RCRequest.NurseRemindData remindData, Callback callback) {
        String json = null;
        String date = null, date2 = null;
        try {
            date = TimeUtils.SDF_DATE_2_HOUR_MIN_SEC.format(remindData.remindData.getTimeRecord());
            date2 = TimeUtils.SDF_DATE_2_HOUR_MIN_SEC.format(remindData.remindData.getCreateTime());
        } catch (Exception e) {
        }

        try {
            json = JsonUtils.pojo2Json(remindData.remindData);
            Map map = JsonUtils.jsonStrToMap(json);
            map.put("TimeRecord", date);
            map.put("CreateTime", date2);
            json = JsonUtils.mapToJson(map);
        } catch (Exception e) {
            callback.onFailure(null);
            return;
        }
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Call<RCRespone> call = iClouder.InsertReturnExeID(body);
        call.enqueue(new RCRetrofitCallback<>(callback));
    }

    synchronized public static void DeleteExeTime(String excID, Callback callback) {
        Map map = new HashMap<String, String>();
        map.put("ExeID", excID);
        String json = JsonUtils.mapToJson(map);
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Call<RCRespone> call = iClouder.DeleteExeTime(body);
        call.enqueue(new RCRetrofitCallback<>(callback));
    }

    synchronized public static void GetPdfFormat(String EducationID, String url, Callback<P_NurseEdu> callback) {
        Call<RCRespone.GetPdfFormatRes> call = iClouder.GetPdfFormat(url);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetPdfFormatRes>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.GetPdfFormatRes result) {
                if (StringUtils.isNotBlank(result.DATA)) {
                    P_NurseEdu edu = Plat.getRealm().where(P_NurseEdu.class).equalTo("EducationID", EducationID)
                            .equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    P_NurseEdu p_nurseEdu = Plat.getRealm().copyFromRealm(edu);
                    p_nurseEdu.setPdfUrl(result.DATA);
                    callback.onSuccess(p_nurseEdu);
                    return false;
                } else {
                    callback.onFailure(null);
                    return true;
                }

            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.GetPdfFormatRes result, Realm realm) {
                P_NurseEdu edu = Plat.getRealm().where(P_NurseEdu.class).equalTo("EducationID", EducationID)
                        .equalTo("OfficeID", Plat.OFFICEID)
                        .equalTo("isNew", true).findFirst();
                edu.setPdfUrl(result.DATA);
            }
        });
    }


    synchronized public static void ModifyNursingEducationByReadNumber(String eduId, Callback callback) {//?
        String json = "\"" + eduId + "\"";
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Call<RCRespone> call = iClouder.ModifyNursingEducationByReadNumber(body);
        call.enqueue(new RCRetrofitCallback<>(callback));
    }
    /*************以下是定时刷新使用***********/

    static Call<RCRespone.ConfigInfoRes> GetConfigInfo(Callback<List<P_ColorConfig>> callback) {
        Call<RCRespone.ConfigInfoRes> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.ConfigInfoRes itemRes, Realm realm) {
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    list.add(p_colorConfig);
                    p_colorConfig.init(null, entry.getKey());
                }
                doFalseAllRealm(realm, P_ColorConfig.class);
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(RCRequest request,Callback<List<P_FindOfficeConfig>> callback) {
        Call<RCRespone.GetOfficeConfigRes> call = iClouder.FindOffice_ConfigByOfficeID(request.officeID);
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

    static Call<RCRespone.NurseItemInfoRes> findNurseItem(RCRequest request, Callback<List<P_NurseItem>> callback) {
        Call<RCRespone.NurseItemInfoRes> call = iClouder.FindNurseItem(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseItemInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseItem.class);
                doFalseAllRealm(realm, P_NurseItemSub.class);
                List<P_NurseItem> list = itemRes.DATA;
                for (P_NurseItem entry : list) {
                    entry.init(null);
                    P_NurseItem nurseItem = realm.copyToRealmOrUpdate(entry, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (entry.getItemSubs() != null) {
                        for (P_NurseItemSub sub : entry.getItemSubs()) {
                            sub.init(null);
                            P_NurseItemSub p_nurseItemSub = realm.copyToRealmOrUpdate(sub, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                            nurseItem.getPeriodItems().add(p_nurseItemSub);
                        }
                    }
                }

            }
        });
        return call;
    }

    static Call<RCRespone.NurseItemRecordInfoRes> findNurseRecordByOfficeID(RCRequest request, Callback<List<P_NurseItemRecord>> callback) {
        Call<RCRespone.NurseItemRecordInfoRes> call = iClouder.FindNurseRecordByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemRecordInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseItemRecordInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseItemRecord.class);
                List<P_NurseItemRecord> list = itemRes.DATA;
                for (P_NurseItemRecord entry : list) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.NurseItemRecordDetailInfoRes> findNursingDetailByOfficeID(RCRequest request, Callback<List<P_NurseItem>> callback) {
        Call<RCRespone.NurseItemRecordDetailInfoRes> call = iClouder.FindNursingDetailByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemRecordDetailInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseItemRecordDetailInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseItemRecordDetail.class);
                List<P_NurseItemRecordDetail> list = itemRes.DATA;
                for (P_NurseItemRecordDetail entry : list) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.OfficeInfoRes> findOfficeAll(Callback<List<P_Office>> callback) {
        Call<RCRespone.OfficeInfoRes> call = iClouder.FindOfficeAll();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.OfficeInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_Office.class);
                List<P_Office> list = itemRes.DATA;
                for (P_Office entry : list) {
                    entry.init(null);
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.BedInfoRes> findBedFileAll(RCRequest request, Callback<List<P_Bed>> callback) {

        Call<RCRespone.BedInfoRes> call = iClouder.FindBedFileAll(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.BedInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_Bed.class);
                for (P_Bed bed : itemRes.DATA)
                    bed.init(null, (short) itemRes.DATA.indexOf(bed));
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.PatientsInfoRes> findPatients(RCRequest request, Callback<List<P_Patient>> callback) {

        Call<RCRespone.PatientsInfoRes> call = iClouder.FindAllPatientsInfo(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientsInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.PatientsInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_Patient.class);
                for (P_Patient patient : itemRes.DATA) {
                    patient.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.PatientEventRes> findAllPatientsEvent(RCRequest request, Callback<List<P_PatientEvent>> callback) {
        Call<RCRespone.PatientEventRes> call = iClouder.FindAllPatientsEvent(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientEventRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.PatientEventRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_PatientEvent.class);
                int index = 0;
                for (P_PatientEvent event : itemRes.DATA) {
                    event.init(null, itemRes.DATA, index);
                    index++;
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.PatientSpendRes> findPatientCost(RCRequest request, Callback<List<P_PatientCost>> callback) {
        Call<RCRespone.PatientSpendRes> call = iClouder.FindAllPatientsSpend(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientSpendRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.PatientSpendRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_PatientCost.class);
                for (P_PatientCost cost : itemRes.DATA) {
                    cost.init(null, request.officeID);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);

            }
        });
        return call;
    }


    public static Call<RCRespone.EduInfoRes> findAllEducation(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.EduInfoRes> call = iClouder.FindAllEducation(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.EduInfoRes>(callback) {

            @Override
            protected boolean afterSuccess(RCRespone.EduInfoRes result) {
                return false;
            }

            @Override
            public void afterSuccessInTransaction(RCRespone.EduInfoRes itemRes, Realm realm) {
                if (realm != null) {
                    doFalseAllRealm(realm, P_NurseEdu.class);
                    for (P_NurseEdu edu : itemRes.DATA) {
                        edu.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }

            }
        });
        return call;
    }

    static Call<RCRespone.DoctorInfoRes> findDoctorAll(Callback<Object> callback) {
        Call<RCRespone.DoctorInfoRes> call = iClouder.FindDoctorByAll();
        call.enqueue(new RCRetrofitCallback<RCRespone.DoctorInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.DoctorInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_Doctor.class);
                for (P_Doctor edu : itemRes.DATA) {
                    edu.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.NurseInfoRes> findNurseByOffice(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseInfoRes> call = iClouder.FindNurseByOffice(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseInfoRes itemRes, Realm realm) {
                // Helper.onSuccess(callback, itemRes.DATA);
                doFalseAllRealm(realm, P_Nurse.class);
                for (P_Nurse edu : itemRes.DATA) {
                    edu.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.NurseGroupInfoRes> findUserGroupByOfficeId(RCRequest.NurseGroupRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseGroupInfoRes> call = iClouder.FindUserGroupByOfficeId(request.officeID, request.currentDate);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseGroupInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseGroupInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_UserGroup.class);
                doFalseAllRealm(realm, P_GroupMembers.class);
                for (P_UserGroup group : itemRes.DATA) {
                    group.init(null, request.currentDate);
                    P_UserGroup userGroup = realm.copyToRealmOrUpdate(group, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    //排序
                    if (group.getGroupMembersList() != null) {
                        group.getGroupMembersList().sort((o1, o2) -> {
                            if (o1.isGroupLeader() && o2.isGroupLeader()) {
                                if (o1.getOrderIndex() > o2.getOrderIndex()) {
                                    return 1;
                                } else
                                    return -1;
                            } else {
                                if (!o1.isGroupLeader() && !o2.isGroupLeader()) {
                                    if (o1.getOrderIndex() > o2.getOrderIndex()) {
                                        return 1;
                                    } else
                                        return -1;
                                }
                                if (o2.isGroupLeader())
                                    return 1;
                                else
                                    return -1;
                            }
                        });
                        for (P_GroupMembers members : group.getGroupMembersList()) {
                            members.init(null);
                            P_GroupMembers members1 = realm.copyToRealmOrUpdate(members, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                            if (members1 != null)
                                userGroup.getMembers().add(members1);
                        }
                    }
                }
//                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.NurseBedGroupInfoRes> findGroupBedRelationByOfficeID(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseBedGroupInfoRes> call = iClouder.FindGroupBedRelationByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseBedGroupInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.NurseBedGroupInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_GroupBedRelation.class);
                for (P_GroupBedRelation group : itemRes.DATA) {
                    group.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.BedFileByUserInfoRes> findNurseBedByOffice(String officeID, String date, Callback<List<P_NurseDocRelationBed>> callback) {

        Call<RCRespone.BedFileByUserInfoRes> call = iClouder.FindBedFileByUserBedOffice(officeID, date);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedFileByUserInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.BedFileByUserInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseDocRelationBed.class);
                for (P_NurseDocRelationBed ebd : itemRes.DATA) {
                    ebd.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }


    static Call<RCRespone.DutyDoctorInfoRes> findAllDutyDoctor(RCRequest request,
                                                               Callback<List<P_DoctorDuty>> callback) {
        Call<RCRespone.DutyDoctorInfoRes> call = iClouder.FindAllDutyDoctor(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.DutyDoctorInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.DutyDoctorInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_DoctorDuty.class);
                for (P_DoctorDuty doctorDuty : itemRes.DATA) {
                    doctorDuty.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    /***数据源刷新+其他手动刷新*/
    synchronized static public Call<RCRespone.BedExchangeInfoRes> findTransBedRecordByToDay(RCRequest request, Callback<List<P_BedExchange>> callback) {
        Call<RCRespone.BedExchangeInfoRes> call = iClouder.FindTransBedRecordByToDay(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedExchangeInfoRes>(callback) {

            @Override
            protected boolean afterSuccess(RCRespone.BedExchangeInfoRes result) {
                return false;
            }

            @Override
            public void afterSuccessInTransaction(RCRespone.BedExchangeInfoRes itemRes, Realm realm) {
                // Helper.onSuccess(callback, itemRes.DATA);
                if (realm == null) {
                    Plat.getRealm().beginTransaction();
                    doFalseAllRealm(Plat.getRealm(), P_BedExchange.class);
                    for (P_BedExchange exchange : itemRes.DATA) {
                        exchange.init(null);
                    }
                    Plat.getRealm().copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    Plat.getRealm().commitTransaction();
                } else {
                    doFalseAllRealm(realm, P_BedExchange.class);
                    for (P_BedExchange exchange : itemRes.DATA) {
                        exchange.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }
            }
        });
        return call;
    }

    /***数据源刷新+其他手动刷新*/
    synchronized static public Call<RCRespone.NoteInfoRes> findMemorandumByTime(RCRequest.NoteRequest request, Callback<List<P_Note>> callback) {
        Call<RCRespone.NoteInfoRes> call = iClouder.FindMemorandumByTime(request.officeID, request.time);
        call.enqueue(new RCRetrofitCallback<RCRespone.NoteInfoRes>(callback) {

            @Override
            protected boolean afterSuccess(RCRespone.NoteInfoRes result) {
                return false;
            }

            @Override
            public void afterSuccessInTransaction(RCRespone.NoteInfoRes itemRes, Realm realm) {
                if (realm == null) {
                    Plat.getRealm().beginTransaction();
                    doFalseAllRealm(Plat.getRealm(), P_Note.class);
                    for (P_Note note : itemRes.DATA) {
                        note.init(null);
                    }
                    Plat.getRealm().copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    Plat.getRealm().commitTransaction();
                } else {
                    // Helper.onSuccess(callback, itemRes.DATA);
                    doFalseAllRealm(realm, P_Note.class);
                    for (P_Note note : itemRes.DATA) {
                        note.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }

            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.ReceiptInfoRes> FindReceiptRecord(RCRequest request, Callback<List<P_Receipt>> callback) {
        Call<RCRespone.ReceiptInfoRes> call = iClouder.FindReceiptRecord(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ReceiptInfoRes>(callback) {

            @Override
            protected boolean afterSuccess(RCRespone.ReceiptInfoRes result) {
                return false;
            }

            @Override
            public void afterSuccessInTransaction(RCRespone.ReceiptInfoRes itemRes, Realm realm) {
                if (realm == null) {
                    Plat.getRealm().beginTransaction();
                    doFalseAllRealm(Plat.getRealm(), P_Receipt.class);
                    for (P_Receipt receipt : itemRes.DATA) {
                        receipt.init(null);
                    }
                    Plat.getRealm().copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    Plat.getRealm().commitTransaction();
                } else {
                    // Helper.onSuccess(callback, itemRes.DATA);
                    doFalseAllRealm(realm, P_Receipt.class);
                    for (P_Receipt receipt : itemRes.DATA) {
                        receipt.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }

            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.TelPhoneInfoRes> FindTelephoneOfficeDirectoryByOfficeID(RCRequest request, Callback<List<P_TelPhone>> callback) {
        Call<RCRespone.TelPhoneInfoRes> call = iClouder.FindTelephoneOfficeDirectoryByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.TelPhoneInfoRes>(callback) {

            @Override
            protected boolean afterSuccess(RCRespone.TelPhoneInfoRes result) {
                return false;
            }

            @Override
            public void afterSuccessInTransaction(RCRespone.TelPhoneInfoRes itemRes, Realm realm) {
                // Helper.onSuccess(callback, itemRes.DATA);
                doFalseAllRealm(realm, P_TelPhone.class);
                for (P_TelPhone telPhone : itemRes.DATA) {
                    telPhone.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.ScheduleTypeInfoRes> findAllScheTypeByOfficeIDAllHaving(RCRequest request, Callback<List<P_ScheduleType>> callback) {
        Call<RCRespone.ScheduleTypeInfoRes> call = iClouder.FindAllScheTypeByOfficeIDAllHaving(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ScheduleTypeInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.ScheduleTypeInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_ScheduleType.class);
                for (P_ScheduleType scheduleType : itemRes.DATA) {
                    scheduleType.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static Call<RCRespone.ResponsibilityGroupInfoRes> findResponsibilityGroupByOfficeId(RCRequest request, Callback<List<P_ResponsibilityGroup>> callback) {
        Call<RCRespone.ResponsibilityGroupInfoRes> call = iClouder.FindResponsibilityGroupByOfficeId(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ResponsibilityGroupInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.ResponsibilityGroupInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_ResponsibilityGroup.class);
                doFalseAllRealm(realm, P_ResponsibilityBedRelation.class);
                for (P_ResponsibilityGroup group : itemRes.DATA) {
                    group.init(null);
                    P_ResponsibilityGroup userGroup = realm.copyToRealmOrUpdate(group, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (group.getResponsibilityBedRelationList() != null) {
                        for (P_ResponsibilityBedRelation members : group.getResponsibilityBedRelationList()) {
                            P_ResponsibilityBedRelation members1 = realm.copyToRealmOrUpdate(members, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                            if (members1 != null)
                                userGroup.getBedRelationList().add(members1);
                        }
                    }
                }

            }
        });
        return call;
    }

    static Call<RCRespone.BindInternetThingsPatient> getAllBindInternetThingsPatient(RCRequest rcRequest, Callback<List<P_BindPatient>> callback) {
        Call<RCRespone.BindInternetThingsPatient> call = iClouder.getBindInternetThingsPatient(rcRequest.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BindInternetThingsPatient>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.BindInternetThingsPatient result, Realm realm) {
                doFalseAllRealm(realm, P_BindPatient.class);
                realm.copyToRealmOrUpdate(result.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    /**
     * 除了定时刷新，也可手动调用
     */
    synchronized public static Call<RCRespone.NurseItemExeRecordInfoRes> getNurseItemExeRecordListByOfficeID(RCRequest request, Callback<List<P_RemindData>> callback) {
        Call<RCRespone.NurseItemExeRecordInfoRes> call = iClouder.GetNurseItemExeRecordListByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemExeRecordInfoRes>(callback) {
            boolean isCall;

            @Override
            public boolean afterSuccess(RCRespone.NurseItemExeRecordInfoRes itemRes) {
                if (callback != null) {
                    itemRes.DATA.stream().forEach(ac -> {
                        ac.init(null);
                    });
                    callback.onSuccess(itemRes.DATA.stream().
                            filter(P_RemindData::isNew).collect(Collectors.toList()));
                }
                isCall = true;
                return !isCall;
            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.NurseItemExeRecordInfoRes itemRes, Realm realm) {
                if (!isCall && callback != null)
                    callback.onSuccess(itemRes.DATA);
                doFalseAllRealm(realm, P_RemindData.class);
                for (P_RemindData itemExeRecord : itemRes.DATA) {
                    itemExeRecord.init(null);
                    if (itemExeRecord.getTimeRecord() != null) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(itemExeRecord.getTimeRecord());
                        calendar.set(Calendar.SECOND, 0);
                        itemExeRecord.setTimeRecord(calendar.getTime());
                    }
//                    if (itemExeRecord.getTimeRecord() == null
//                            || itemExeRecord.getTimeRecord().getTime() < TimeUtils.getNowTime()) {
//                        itemExeRecord.setNew(false);
//                    } else
//                        itemExeRecord.setNew(true);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    synchronized public static Call<RCRespone.FindGenericDictionaryRes> FindGenericDictionaryByType(String classtype) {
        Call<RCRespone.FindGenericDictionaryRes> call = iClouder.FindGenericDictionaryByType(classtype);
        call.enqueue(new RCRetrofitCallback<RCRespone.FindGenericDictionaryRes>(null) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.FindGenericDictionaryRes itemRes, Realm realm) {
                allRealmPojos.add(P_NursePosAndLevel.class);
                RealmResults<P_NursePosAndLevel> realmResults = realm.where(P_NursePosAndLevel.class).equalTo("ClassType", classtype).findAll();
                realmResults.setBoolean("isNew", false);
                for (P_NursePosAndLevel nursePosAndLevel : itemRes.DATA) {
                    nursePosAndLevel.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    synchronized public static Call<RCRespone.GetAllSignsNameAsToColumnsRes> GetAllSignsNameAsToColumns(RCRequest request) {
        Call<RCRespone.GetAllSignsNameAsToColumnsRes> call = iClouder.GetAllSignsNameAsToColumns(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetAllSignsNameAsToColumnsRes>(null) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.GetAllSignsNameAsToColumnsRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_PatientItemRecord.class);
                for (P_PatientItemRecord nursePosAndLevel : itemRes.DATA) {
                    nursePosAndLevel.init(null);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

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
                startProfile = RCRetrofitCallback.startProfile(new short[28], new VoidCallback() {
                    @Override
                    public void onSuccess() {
                        if (LogLevel.LOG2)
                            VLog.i(Plat.BuildConfig.INIT_TAG, "------》onSuccess 基础网络请求成功 onSuccess");
                        EventUtils.postEvent(new Event.AppInitErrorEvent(true));

                    }

                    @Override
                    public void onFailure(Throwable t) {
                        if (LogLevel.LOG2)
                            VLog.i(Plat.BuildConfig.INIT_TAG, "------》onFailure 基础网络请求失败 onFailure");
                        EventUtils.postEvent(new Event.AppInitErrorEvent(false));
                    }
                });
            } else {
                startProfile = RCRetrofitCallback.startProfile(new short[28], null);
            }
            HTTP_REQUEST_TIMES++;
            if (LogLevel.LOG2)
                VLog.i(Plat.BuildConfig.INIT_TAG, "------》 基础网络请求更新请求  " + startProfile);
            if (!startProfile)
                return;
            synchronized (HttpRestCloudService.class) {
                RestfulService.Init_Request_Url.put("isALL", false);
                for (String url : RestfulService.Init_Request_Url.keySet()) {
                    RestfulService.Init_Request_Url.put(url, false);
                }
                RCRequest request = new RCRequest(Plat.OFFICEID);
                HttpRestCloudService.GetConfigInfo(null);
                HttpRestCloudService.FindOffice_ConfigByOfficeID(request,null);
                HttpRestCloudService.findNurseItem(request, null);
                HttpRestCloudService.findNurseRecordByOfficeID(request, null);
                HttpRestCloudService.findDoctorAll(null);
                HttpRestCloudService.FindGenericDictionaryByType("护士职称");
                HttpRestCloudService.FindGenericDictionaryByType("护士层级");
                HttpRestCloudService.findNurseByOffice(request, null);
                HttpRestCloudService.findUserGroupByOfficeId(new RCRequest.NurseGroupRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                        null);
                HttpRestCloudService.findGroupBedRelationByOfficeID(request, null);
//        HttpRestCloudService.findNurseBedByOffice(request, null);
                HttpRestCloudService.findOfficeAll(null);
                HttpRestCloudService.findBedFileAll(request, null);
                HttpRestCloudService.findPatients(request, null);
                HttpRestCloudService.findAllPatientsEvent(request, null);
                HttpRestCloudService.findPatientCost(request, null);
                HttpRestCloudService.findAllEducation(request, null);
                HttpRestCloudService.findAllDutyDoctor(request, null);
                HttpRestCloudService.findTransBedRecordByToDay(request, null);
                HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                        null);
                HttpRestCloudService.FindReceiptRecord(request, null);
                HttpRestCloudService.FindTelephoneOfficeDirectoryByOfficeID(request, null);
                HttpRestCloudService.findAllScheTypeByOfficeIDAllHaving(request, null);
//            HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(request, null, null);
                HttpRestCloudService.findResponsibilityGroupByOfficeId(request, null);
                HttpRestCloudService.findNurseBedByOffice(request.officeID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE), null);
                HttpRestCloudService.findNursingDetailByOfficeID(request, null);
                HttpRestCloudService.getNurseItemExeRecordListByOfficeID(request, null);
                HttpRestCloudService.getAllBindInternetThingsPatient(request, null);
                HttpRestCloudService.GetAllSignsNameAsToColumns(request);
                while (true) {
                    if (RestfulService.Init_Request_Url.size() > 29) {
                        ToastUtils.showShort(new String("刷新出现错误呀 " + RestfulService.Init_Request_Url.size()));
                    }
                    if (RestfulService.Init_Request_Url.size() >= 29) {
//                        ToastUtils.showShort(new String("刷新==22"));
                        RestfulService.Init_Request_Url.put("isALL", true);
                        break;
                    }
                }
            }

        }


    }
}
