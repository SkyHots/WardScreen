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
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Doctor;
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
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.patient.P_Advice;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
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
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    static public IRestService initRestfulApi() {
        if (iClouder == null) {
            synchronized (HttpRestCloudService.class) {
                if (iClouder == null)
                    iClouder = Plat.restfulService.createApi(IRestService.class);
            }
        }
        return iClouder;
    }

    synchronized static public Call<RCRespone.HospitalNameInfoRes> GetHospitalName(Callback<P_Hospital> callback) {//?
        Call<RCRespone.HospitalNameInfoRes> call = iClouder.GetHospitalName();
        call.enqueue(new RCRetrofitCallback<RCRespone.HospitalNameInfoRes>(callback) {
            @Override
            protected void afterSuccess(RCRespone.HospitalNameInfoRes result, Realm r) {
                P_Hospital hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else
                    callback.onSuccess(hospital);
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames(Callback<List<P_Hospital>> callback) {//?
        Call<RCRespone.OfficeNamesInfoRes> call = iClouder.FindOfficeNames();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeNamesInfoRes>(callback) {
            @Override
            protected void afterSuccess(RCRespone.OfficeNamesInfoRes result, Realm r) {
                List<P_Hospital> hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else
                    callback.onSuccess(hospital);
            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.DocAdviceInfoRes> QueryMedordByInhosId(String inhosid, int inhosTimes
            , String methodType, Callback<List<P_Advice>> callback) {//?
        Call<RCRespone.DocAdviceInfoRes> call = iClouder.QueryMedordByInhosId(inhosid, inhosTimes, Plat.OFFICEID, methodType);
        call.enqueue(new RCRetrofitCallback<RCRespone.DocAdviceInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.DocAdviceInfoRes itemRes, Realm realm) {
                if (callback != null)
                    callback.onSuccess(itemRes.DATA);
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.NurseTempItemInfoRes> findConditionsItemSetByItemId(String officeID, String itemID, Callback<List<P_NurseTempItem>> callback) {//?
        Call<RCRespone.NurseTempItemInfoRes> call = iClouder.FindConditionsItemSetByItemId(officeID, itemID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseTempItemInfoRes itemRes, Realm r) {
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    doFalseAllRealm(realm, P_NurseTempItem.class);
                    doFalseAllRealm(realm, P_NurseTempItemSub.class);
                    for (P_NurseTempItem entry : itemRes.DATA) {
                        entry.init(null);
                        P_NurseTempItem nurseItem = realm.copyToRealmOrUpdate(entry, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                        if (entry.getConditionRule() != null) {
                            for (P_NurseTempItemSub sub : entry.getConditionRule()) {
                                P_NurseTempItemSub p_nurseItemSub = realm.copyToRealmOrUpdate(sub, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                                nurseItem.getNurseTempItemSubs().add(p_nurseItemSub);
                            }
                        }
                    }

                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindConditionsItemSetByItemId 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindConditionsItemSetByItemId 失败数据快照更新  " + onError.toString());
                });

            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.NurseTempItemConditionInfoRes> findRecordsByConditionId(String officeID, String FrequencyID, Callback<List<P_NurseTempItemCondition>> callback) {//?
        Call<RCRespone.NurseTempItemConditionInfoRes> call = iClouder.FindRecordsByConditionId(officeID, FrequencyID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemConditionInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseTempItemConditionInfoRes itemRes, Realm r) {
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    doFalseAllRealm(realm, P_NurseTempItemCondition.class);
                    for (P_NurseTempItemCondition entry : itemRes.DATA) {
                        entry.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindConditionsItemSetByItemId 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindConditionsItemSetByItemId 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    synchronized static public Call<RCRespone.PatientAllSignDetailRecordInfoRes> GetAllSignsDetailRecord(String officeid, String inhosid
            , String StartTime, Callback<List<P_PatientRecord>> callback) {//?
        Call<RCRespone.PatientAllSignDetailRecordInfoRes> call = iClouder.GetAllSignsDetailRecord(officeid, inhosid, StartTime);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientAllSignDetailRecordInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientAllSignDetailRecordInfoRes itemRes, Realm r) {
                RCRespone.PatientAllSignDetailRecordInfoRes.Sub data = itemRes.DATA;
                if (callback != null && data.Table != null)
                    callback.onSuccess(data.Table);
                else
                    callback.onFailure(null);
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone.FindSchedulingRecordVMs> FindSchedulingRecordVMs(short queryType, Callback<List<P_WeekSchedule>> callback, @NonNull String startDateTime, @NonNull String endDateTime) {
        Call<RCRespone.FindSchedulingRecordVMs> call = iClouder.FindSchedulingRecordVMs(Plat.OFFICEID, queryType, startDateTime, endDateTime);
        call.enqueue(new RCRetrofitCallback<RCRespone.FindSchedulingRecordVMs>(callback) {
            @Override
            public void afterSuccess(RCRespone.FindSchedulingRecordVMs itemRes, Realm r) {
                if (itemRes.DATA != null) {
                    callback.onSuccess(itemRes.DATA);
                } else
                    callback.onFailure(null);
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
            public void afterSuccess(RCRespone.NursePlanThreeSchedule itemRes, Realm realm) {
                if (itemRes.DATA != null && itemRes.DATA.size() > 0) {
                    callback.onSuccess(itemRes.DATA);
                } else
                    callback.onFailure(new Throwable("数据为空"));
            }
        });
        return call;
    }

    synchronized static public Call<RCRespone> InsertTransBedRecord(RCRequest.BedExchangeRequest request, Callback callback) throws Exception {
//        String string = JsonUtils.pojo2Json(request);
//        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), string);
        Call<RCRespone> call = iClouder.InsertTransBedRecord(request);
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
            public void afterSuccess(RCRespone.SchedulingInfoRes itemRes, Realm realm) {
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                    return;
                }
            }
        });
        return call;
    }


    synchronized public static void likeEduLesson(String eduId, Callback callback) {//?
        String json = "{\"Educationid\":\"" + eduId + "\"}";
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

    synchronized public static void GetPdfFormat(String url) {
        Call<RCRespone.GetPdfFormatRes> call = iClouder.GetPdfFormat(url);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetPdfFormatRes>(null) {
            @Override
            protected void afterSuccess(RCRespone.GetPdfFormatRes result, Realm realm) {
            }
        });
    }


    /*************以下是定时刷新使用***********/

    static Call<RCRespone.ConfigInfoRes> GetConfigInfo(Callback<List<P_ColorConfig>> callback) {
        Call<RCRespone.ConfigInfoRes> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.ConfigInfoRes itemRes, Realm realm) {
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

    static Call<RCRespone.NurseItemInfoRes> findNurseItem(RCRequest request, Callback<List<P_NurseItem>> callback) {
        Call<RCRespone.NurseItemInfoRes> call = iClouder.FindNurseItem(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseItemInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_NurseItem.class);
                doFalseAllRealm(realm, P_NurseItemSub.class);
                List<P_NurseItem> list = itemRes.DATA;
                for (P_NurseItem entry : list) {
                    entry.init(null);
                    P_NurseItem nurseItem = realm.copyToRealmOrUpdate(entry, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (entry.getItemSubs() != null) {
                        for (P_NurseItemSub sub : entry.getItemSubs()) {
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
            public void afterSuccess(RCRespone.NurseItemRecordInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.NurseItemRecordDetailInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.OfficeInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.BedInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.PatientsInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.PatientEventRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.PatientSpendRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_PatientCost.class);
                for (P_PatientCost cost : itemRes.DATA) {
                    cost.init(null, request.officeID);
                }
                realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);

            }
        });
        return call;
    }


    static Call<RCRespone.EduInfoRes> findAllEducation(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.EduInfoRes> call = iClouder.FindAllEducation(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.EduInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.EduInfoRes itemRes, Realm realm) {
                if (realm != null) {
                    doFalseAllRealm(realm, P_NurseEdu.class);
                    for (P_NurseEdu edu : itemRes.DATA) {
                        edu.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                } else {
                    Plat.getRealm().executeTransaction(realm1 -> {
                        doFalseAllRealm(realm1, P_NurseEdu.class);
                        for (P_NurseEdu edu : itemRes.DATA) {
                            edu.init(null);
                        }
                        realm1.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    });
                }

            }
        });
        return call;
    }

    static Call<RCRespone.DoctorInfoRes> findDoctorAll(Callback<Object> callback) {
        Call<RCRespone.DoctorInfoRes> call = iClouder.FindDoctorByAll();
        call.enqueue(new RCRetrofitCallback<RCRespone.DoctorInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.DoctorInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.NurseInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.NurseGroupInfoRes itemRes, Realm realm) {
                doFalseAllRealm(realm, P_UserGroup.class);
                doFalseAllRealm(realm, P_GroupMembers.class);
                for (P_UserGroup group : itemRes.DATA) {
                    group.init(null, request.currentDate);
                    P_UserGroup userGroup = realm.copyToRealmOrUpdate(group, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    if (group.getGroupMembersList() != null) {
                        for (P_GroupMembers members : group.getGroupMembersList()) {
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
            public void afterSuccess(RCRespone.NurseBedGroupInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.BedFileByUserInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.DutyDoctorInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.BedExchangeInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.NoteInfoRes itemRes, Realm realm) {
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

    static Call<RCRespone.ScheduleTypeInfoRes> findAllScheTypeByOfficeIDAllHaving(RCRequest request, Callback<List<P_ScheduleType>> callback) {
        Call<RCRespone.ScheduleTypeInfoRes> call = iClouder.FindAllScheTypeByOfficeIDAllHaving(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ScheduleTypeInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.ScheduleTypeInfoRes itemRes, Realm realm) {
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
            public void afterSuccess(RCRespone.ResponsibilityGroupInfoRes itemRes, Realm realm) {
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
            protected void afterSuccess(RCRespone.BindInternetThingsPatient result, Realm realm) {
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
            @Override
            public void afterSuccess(RCRespone.NurseItemExeRecordInfoRes itemRes, Realm realm) {
                // Helper.onSuccess(callback, itemRes.DATA);
                if (realm == null) {
                    if (callback != null)
                        callback.onSuccess(itemRes.DATA);
                    Plat.getRealm().beginTransaction();
                    doFalseAllRealm(Plat.getRealm(), P_RemindData.class);
                    for (P_RemindData itemExeRecord : itemRes.DATA) {
                        itemExeRecord.init(null);
                    }
                    Plat.getRealm().copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    Plat.getRealm().commitTransaction();
                } else {
                    doFalseAllRealm(realm, P_RemindData.class);
                    for (P_RemindData itemExeRecord : itemRes.DATA) {
                        itemExeRecord.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }

            }
        });
        return call;
    }

    public static Set<Class> allRealmPojos = Sets.newHashSet();

    static <T extends RealmModel> void doFalseAllRealm(Realm realm, Class<T> clazz) {
        allRealmPojos.add(clazz);
        RealmResults<T> realmResults = realm.where(clazz).findAll();
        realmResults.setBoolean("isNew", false);
    }

    static int HTTP_REQUEST_TIMES = Integer.MIN_VALUE;//请求次数

    public static class ModelHttp {
        public static void refresh() {
            boolean startProfile;
            if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE) {
                startProfile = RCRetrofitCallback.startProfile(new short[22], new VoidCallback() {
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
                startProfile = RCRetrofitCallback.startProfile(new short[22], null);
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
                HttpRestCloudService.findNurseItem(request, null);
                HttpRestCloudService.findNurseRecordByOfficeID(request, null);
                HttpRestCloudService.findDoctorAll(null);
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
                HttpRestCloudService.findAllScheTypeByOfficeIDAllHaving(request, null);
//            HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(request, null, null);
                HttpRestCloudService.findResponsibilityGroupByOfficeId(request, null);
                HttpRestCloudService.findNurseBedByOffice(request.officeID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE), null);
                HttpRestCloudService.findNursingDetailByOfficeID(request, null);
                HttpRestCloudService.getNurseItemExeRecordListByOfficeID(request, null);
                HttpRestCloudService.getAllBindInternetThingsPatient(request, null);
                while (true) {
                    if (RestfulService.Init_Request_Url.size() > 23) {
                        ToastUtils.showShort(new String("刷新出现错误呀 " + RestfulService.Init_Request_Url.size()));
                    }
                    if (RestfulService.Init_Request_Url.size() >= 23) {
//                        ToastUtils.showShort(new String("刷新==22"));
                        RestfulService.Init_Request_Url.put("isALL", true);
                        break;
                    }
                }
            }

        }


    }
}
