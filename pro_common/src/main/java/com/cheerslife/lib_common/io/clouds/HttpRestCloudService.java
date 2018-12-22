package com.cheerslife.lib_common.io.clouds;


import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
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
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemExeRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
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
import com.cheerslife.services.AbsService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

import io.realm.ImportFlag;
import io.realm.Realm;
import io.realm.RealmModel;
import io.realm.RealmObject;
import io.realm.RealmResults;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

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

    static public Call<RCRespone.HospitalNameInfoRes> GetHospitalName(Callback<P_Hospital> callback) {
        Call<RCRespone.HospitalNameInfoRes> call = iClouder.GetHospitalName();
        call.enqueue(new RCRetrofitCallback<RCRespone.HospitalNameInfoRes>(callback) {
            @Override
            protected void afterSuccess(RCRespone.HospitalNameInfoRes result) {
                P_Hospital hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else
                    callback.onSuccess(hospital);
            }
        });
        return call;
    }

    static public Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames(Callback<List<P_Hospital>> callback) {
        Call<RCRespone.OfficeNamesInfoRes> call = iClouder.FindOfficeNames();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeNamesInfoRes>(callback) {
            @Override
            protected void afterSuccess(RCRespone.OfficeNamesInfoRes result) {
                List<P_Hospital> hospital = result.DATA;
                if (hospital == null)
                    callback.onFailure(null);
                else
                    callback.onSuccess(hospital);
            }
        });
        return call;
    }

    static public Call<RCRespone.ConfigInfoRes> GetConfigInfo(Callback<List<P_ColorConfig>> callback) {
        Call<RCRespone.ConfigInfoRes> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.ConfigInfoRes itemRes) {
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    list.add(p_colorConfig);
                    p_colorConfig.init(null, entry.getKey());
                }
                if (LogLevel.LOG2)
                    VLog.i("/ColorConfig/FindColorConfigAll 开始插入数据快照 " + SystemClock.uptimeMillis());

                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_ColorConfig = realm.where(P_ColorConfig.class).findAll();
                    if (P_ColorConfig != null)
                        P_ColorConfig.deleteAllFromRealm();
                    realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ColorConfig/FindColorConfigAll 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ColorConfig/FindColorConfigAll 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.NurseItemInfoRes> findNurseItem(RCRequest request, Callback<List<P_NurseItem>> callback) {
        Call<RCRespone.NurseItemInfoRes> call = iClouder.FindNurseItem(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseItemInfoRes itemRes) {
                List<P_NurseItem> list = itemRes.DATA;
                if (LogLevel.LOG2)
                    VLog.i("/NurseItem/FindNurseItem 开始插入数据快照 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_NurseItem = realm.where(P_NurseItem.class).findAll();
                    if (P_NurseItem != null)
                        P_NurseItem.deleteAllFromRealm();
                    RealmResults P_NurseItemSub = realm.where(P_NurseItemSub.class).findAll();
                    if (P_NurseItemSub != null)
                        P_NurseItemSub.deleteAllFromRealm();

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

                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNurseItem 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNurseItem 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.NurseItemRecordInfoRes> findNurseRecordByOfficeID(RCRequest request, Callback<List<P_NurseItemRecord>> callback) {
        Call<RCRespone.NurseItemRecordInfoRes> call = iClouder.FindNurseRecordByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemRecordInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseItemRecordInfoRes itemRes) {
                List<P_NurseItemRecord> list = itemRes.DATA;
                for (P_NurseItemRecord entry : list) {
                    entry.init(null);
                }
                if (LogLevel.LOG2)
                    VLog.i("/NurseItem/FindNurseRecordByOfficeID 开始插入数据快照 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_NurseItemRecord = realm.where(P_NurseItemRecord.class).findAll();
                    if (P_NurseItemRecord != null)
                        P_NurseItemRecord.deleteAllFromRealm();
                    realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNurseRecordByOfficeID 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNurseRecordByOfficeID 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.NurseTempItemInfoRes> findConditionsItemSetByItemId(String officeID, String itemID, Callback<List<P_NurseTempItem>> callback) {
        Call<RCRespone.NurseTempItemInfoRes> call = iClouder.FindConditionsItemSetByItemId(officeID, itemID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseTempItemInfoRes itemRes) {
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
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


    static public Call<RCRespone.NurseTempItemConditionInfoRes> findRecordsByConditionId(String officeID, String FrequencyID, Callback<List<P_NurseTempItemCondition>> callback) {
        Call<RCRespone.NurseTempItemConditionInfoRes> call = iClouder.FindRecordsByConditionId(officeID, FrequencyID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseTempItemConditionInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseTempItemConditionInfoRes itemRes) {
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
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


    static public Call<RCRespone.NurseItemRecordDetailInfoRes> findNursingDetailByOfficeID(RCRequest request, Callback<List<P_NurseItem>> callback) {
        Call<RCRespone.NurseItemRecordDetailInfoRes> call = iClouder.FindNursingDetailByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemRecordDetailInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseItemRecordDetailInfoRes itemRes) {
                List<P_NurseItemRecordDetail> list = itemRes.DATA;
                for (P_NurseItemRecordDetail entry : list) {
                    entry.init(null);
                }
                if (LogLevel.LOG2)
                    VLog.i("/NurseItem/FindNursingDetailByOfficeID 开始插入数据快照 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_NurseItemRecordDetail.class);
                    realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNursingDetailByOfficeID 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/NurseItem/FindNursingDetailByOfficeID 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.OfficeInfoRes> findOfficeAll(Callback<List<P_Office>> callback) {
        Call<RCRespone.OfficeInfoRes> call = iClouder.FindOfficeAll();
        call.enqueue(new RCRetrofitCallback<RCRespone.OfficeInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.OfficeInfoRes itemRes) {
                List<P_Office> list = itemRes.DATA;
                for (P_Office entry : list) {
                    entry.init(null);
                }
                if (LogLevel.LOG2)
                    VLog.i("/ScreenBase/FindOfficeAll 开始插入数据快照 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_Office = realm.where(P_Office.class).findAll();
                    if (P_Office != null)
                        P_Office.deleteAllFromRealm();
                    realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ScreenBase/FindOfficeAll 成功插入完数据快照 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG2)
                        VLog.i("/ScreenBase/FindOfficeAll 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.BedInfoRes> findBedFileAll(RCRequest request, Callback<List<P_Bed>> callback) {

        Call<RCRespone.BedInfoRes> call = iClouder.FindBedFileAll(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.BedInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_Bed = realm.where(P_Bed.class).findAll();
                    if (P_Bed != null)
                        P_Bed.deleteAllFromRealm();
                    for (P_Bed bed : itemRes.DATA)
                        bed.init(null, (short) itemRes.DATA.indexOf(bed));
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/ScreenBase/FindBedFileAll 成功数据快照更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/ScreenBase/FindBedFileAll 失败数据快照更新  " + onError.toString());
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

                    RealmResults P_Patient = realm.where(P_Patient.class).findAll();
                    if (P_Patient != null)
                        P_Patient.deleteAllFromRealm();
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
                        VLog.i("/Patient/FindPatientInfoByOffice 成功数据快照更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientInfoByOffice 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.PatientEventRes> findAllPatientsEvent(RCRequest request, Callback<List<P_PatientEvent>> callback) {
        Call<RCRespone.PatientEventRes> call = iClouder.FindAllPatientsEvent(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientEventRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientEventRes itemRes) {
                if (LogLevel.LOG2)
                    VLog.i("/Patient/FindPatientEventRecordByOffice 开始插入数据快照 " + SystemClock.uptimeMillis());
                Plat.getRealm().executeTransactionAsync(realm -> {
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    RealmResults P_PatientEvent = realm.where(P_PatientEvent.class).findAll();
                    if (P_PatientEvent != null)
                        P_PatientEvent.deleteAllFromRealm();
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
                        VLog.i("/Patient/FindPatientEventRecordByOffice 成功数据快照更新成功 " + SystemClock.uptimeMillis());
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/FindPatientEventRecordByOffice 失败数据快照更新  " + onError.toString());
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
                    RealmResults P_PatientCost = realm.where(P_PatientCost.class).findAll();
                    if (P_PatientCost != null)
                        P_PatientCost.deleteAllFromRealm();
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
                        VLog.i("/Patient/QueryPatientSpend 成功数据快照更新成功");
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Patient/QueryPatientSpend 失败数据快照更新  " + onError.toString());
                });

            }
        });
        return call;
    }


    static public Call<RCRespone.EduInfoRes> findAllEducation(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.EduInfoRes> call = iClouder.FindAllEducation(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.EduInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.EduInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_NurseEdu.class);
                    for (P_NurseEdu edu : itemRes.DATA) {
                        edu.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Education/FindNursingEducationByOffice 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Education/FindNursingEducationByOffice 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Education/FindNursingEducationByOffice 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.DoctorInfoRes> findDoctorAll(Callback<Object> callback) {
        long time = SystemClock.uptimeMillis();
        Call<RCRespone.DoctorInfoRes> call = iClouder.FindDoctorByAll();
        call.enqueue(new RCRetrofitCallback<RCRespone.DoctorInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.DoctorInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                VLog.i("20181206123", (SystemClock.uptimeMillis() - time) + "  时间时间");
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                for (P_Doctor edu : itemRes.DATA) {
                    edu.init(null);
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_Doctor = realm.where(P_Doctor.class).findAll();
                    if (P_Doctor != null)
                        P_Doctor.deleteAllFromRealm();
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Doctor/FindDoctorByAll 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Doctor/FindDoctorByAll 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Doctor/FindDoctorByAll 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.NurseInfoRes> findNurseByOffice(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseInfoRes> call = iClouder.FindNurseByOffice(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                for (P_Nurse edu : itemRes.DATA) {
                    edu.init(null);
                }
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_Nurse = realm.where(P_Nurse.class).findAll();
                    if (P_Nurse != null)
                        P_Nurse.deleteAllFromRealm();
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Nurse/FindStaffAllByStaffType 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Nurse/FindStaffAllByStaffType 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Nurse/FindStaffAllByStaffType 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.NurseGroupInfoRes> findUserGroupByOfficeId(RCRequest.NurseGroupRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseGroupInfoRes> call = iClouder.FindUserGroupByOfficeId(request.officeID, request.currentDate);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseGroupInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseGroupInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_UserGroup = realm.where(P_UserGroup.class).findAll();
                    if (P_UserGroup != null)
                        P_UserGroup.deleteAllFromRealm();
                    RealmResults P_GroupMembers = realm.where(P_GroupMembers.class).findAll();
                    if (P_GroupMembers != null)
                        P_GroupMembers.deleteAllFromRealm();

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
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindUserGroupByOfficeId 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindUserGroupByOfficeId 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindUserGroupByOfficeId 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.NurseBedGroupInfoRes> findGroupBedRelationByOfficeID(RCRequest request, Callback<Object> callback) {

        Call<RCRespone.NurseBedGroupInfoRes> call = iClouder.FindGroupBedRelationByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseBedGroupInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseBedGroupInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults P_GroupBedRelation = realm.where(P_GroupBedRelation.class).findAll();
                    if (P_GroupBedRelation != null)
                        P_GroupBedRelation.deleteAllFromRealm();
                    for (P_GroupBedRelation group : itemRes.DATA) {
                        group.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindScheduling_GroupBedRelationByOfficeID 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindScheduling_GroupBedRelationByOfficeID 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindScheduling_GroupBedRelationByOfficeID 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.BedFileByUserInfoRes> findNurseBedByOffice(String officeID, String date, Callback<List<P_NurseDocRelationBed>> callback) {

        Call<RCRespone.BedFileByUserInfoRes> call = iClouder.FindBedFileByUserBedOffice(officeID, date);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedFileByUserInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.BedFileByUserInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                if (callback != null)
                    callback.onSuccess(itemRes.DATA);

                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_NurseDocRelationBed.class);
                    for (P_NurseDocRelationBed ebd : itemRes.DATA) {
                        ebd.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Nurse/FindBedFileByUserBedOffice 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Nurse/FindBedFileByUserBedOffice 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Nurse/FindBedFileByUserBedOffice 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.NursePlanThreeSchedule> findNurseBedByOffice(RCRequest.NurseThreePlanRequest request,
                                                                              Callback<List<P_ThreePlanSchedule>> callback) {

        Call<RCRespone.NursePlanThreeSchedule> call = iClouder.FindSchdulingByDate(request.officeID,
                request.userid, TimeUtils.SDF_DATE.format(request.startTime), TimeUtils.SDF_DATE.format(request.endTime));
        call.enqueue(new RCRetrofitCallback<RCRespone.NursePlanThreeSchedule>(callback) {
            @Override
            public void afterSuccess(RCRespone.NursePlanThreeSchedule itemRes) {
                if (itemRes.DATA != null && itemRes.DATA.size() > 0) {
                    callback.onSuccess(itemRes.DATA);
                } else
                    callback.onFailure(new Throwable("数据为空"));
            }
        });
        return call;
    }


    static public Call<RCRespone.DutyDoctorInfoRes> findAllDutyDoctor(RCRequest request,
                                                                      Callback<List<P_DoctorDuty>> callback) {
        Call<RCRespone.DutyDoctorInfoRes> call = iClouder.FindAllDutyDoctor(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.DutyDoctorInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.DutyDoctorInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_DoctorDuty.class);
                    for (P_DoctorDuty doctorDuty : itemRes.DATA) {
                        doctorDuty.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindDoctorDutyRelativeByOfficeID 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindDoctorDutyRelativeByOfficeID 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindDoctorDutyRelativeByOfficeID 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.BedExchangeInfoRes> findTransBedRecordByToDay(RCRequest request, Callback<List<P_BedExchange>> callback) {
        Call<RCRespone.BedExchangeInfoRes> call = iClouder.FindTransBedRecordByToDay(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedExchangeInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.BedExchangeInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_BedExchange.class);
                    for (P_BedExchange exchange : itemRes.DATA) {
                        exchange.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/TransBed/FindTransBedRecordByToDay 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/TransBed/FindTransBedRecordByToDay 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/TransBed/FindTransBedRecordByToDay 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.NoteInfoRes> findMemorandumByTime(RCRequest.NoteRequest request, Callback<List<P_Note>> callback) {
        Call<RCRespone.NoteInfoRes> call = iClouder.FindMemorandumByTime(request.officeID, request.time);
        call.enqueue(new RCRetrofitCallback<RCRespone.NoteInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NoteInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_Note.class);
                    for (P_Note note : itemRes.DATA) {
                        note.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Memorandum/FindMemorandumByTime 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Memorandum/FindMemorandumByTime 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Memorandum/FindMemorandumByTime 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone> updateMemorandum(P_Note note, Callback callback) {
        try {
            String json = JsonUtils.pojo2Json(note);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.UpdateMemorandum(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return null;
        }
    }

    static public Call<RCRespone> deleteMemorandum(String entityId, Callback callback) {
        try {
            String json = JsonUtils.pojo2Json(entityId);
            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Call<RCRespone> call = iClouder.DeleteMemorandum(body);
            call.enqueue(new RCRetrofitCallback<>(callback));
            return call;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            return null;
        }
    }

    static public Call<RCRespone.ScheduleTypeInfoRes> findAllScheTypeByOfficeIDAllHaving(RCRequest request, Callback<List<P_ScheduleType>> callback) {
        Call<RCRespone.ScheduleTypeInfoRes> call = iClouder.FindAllScheTypeByOfficeIDAllHaving(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ScheduleTypeInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.ScheduleTypeInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_ScheduleType.class);
                    for (P_ScheduleType scheduleType : itemRes.DATA) {
                        scheduleType.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindAllScheTypeByOfficeIDAllHaving 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindAllScheTypeByOfficeIDAllHaving 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindAllScheTypeByOfficeIDAllHaving 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.SchedulingInfoRes> findSchedilingInfoRecordByDateOfficed(RCRequest request, String date, Callback<List<P_SchedulingInfo>> callback) {
        String queryDate = date;
        if (StringUtils.isBlank(date))
            queryDate = TimeUtils.getNowTimeToString(TimeUtils.SDF_DATE);
        Call<RCRespone.SchedulingInfoRes> call = iClouder.FindSchedilingInfoRecordByDateOfficeID(request.officeID, queryDate);
        String finalQueryDate = queryDate;
        call.enqueue(new RCRetrofitCallback<RCRespone.SchedulingInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.SchedulingInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                if (callback != null) {
                    callback.onSuccess(itemRes.DATA);
                    return;
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_SchedulingInfo.class);
                    for (P_SchedulingInfo schedulingInfo : itemRes.DATA) {
                        schedulingInfo.init(null, finalQueryDate);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindSchedilingInfoRecordByDateOffic 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindSchedilingInfoRecordByDateOffic 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindSchedilingInfoRecordByDateOffic 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }


    static public Call<RCRespone.ResponsibilityGroupInfoRes> findResponsibilityGroupByOfficeId(RCRequest request, Callback<List<P_ResponsibilityGroup>> callback) {
        Call<RCRespone.ResponsibilityGroupInfoRes> call = iClouder.FindResponsibilityGroupByOfficeId(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.ResponsibilityGroupInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.ResponsibilityGroupInfoRes itemRes) {
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_ResponsibilityGroup.class);
                    delRealm(realm, P_ResponsibilityBedRelation.class);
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
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindResponsibilityGroupByOfficeId 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/OrderClass/FindResponsibilityGroupByOfficeId 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/OrderClass/FindResponsibilityGroupByOfficeId 失败数据快照更新  " + onError.toString());
                });

            }
        });
        return call;
    }


    public static Call<RCRespone.BindInternetThingsPatient> getAllBindInternetThingsPatient(RCRequest rcRequest, Callback<List<P_BindPatient>> callback) {
        Call<RCRespone.BindInternetThingsPatient> call = iClouder.getBindInternetThingsPatient(rcRequest.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.BindInternetThingsPatient>(callback) {
            @Override
            protected void afterSuccess(RCRespone.BindInternetThingsPatient result) {
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_BindPatient.class);
                    for (P_BindPatient patient : result.DATA) {
                        P_BindPatient bindPatient = realm.copyToRealmOrUpdate(patient, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    }
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Iot/GetIotMeasureInfoVMs 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/Iot/GetIotMeasureInfoVMs 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/Iot/GetIotMeasureInfoVMs 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    public static void likeEduLesson(String eduId) {
        Call<RCRespone.LikeEduLesson> call = iClouder.likeEduLesson(eduId);
        call.enqueue(new retrofit2.Callback<RCRespone.LikeEduLesson>() {
            @Override
            public void onResponse(Call<RCRespone.LikeEduLesson> call, Response<RCRespone.LikeEduLesson> response) {
                VLog.i("like " + eduId + " success");
            }

            @Override
            public void onFailure(Call<RCRespone.LikeEduLesson> call, Throwable t) {
                VLog.i("like " + eduId + " error");
            }
        });
    }

    static public Call<RCRespone.NurseItemExeRecordInfoRes> getNurseItemExeRecordListByOfficeID(RCRequest request, Callback<List<P_NurseItemExeRecord>> callback) {
        Call<RCRespone.NurseItemExeRecordInfoRes> call = iClouder.GetNurseItemExeRecordListByOfficeID(request.officeID);
        call.enqueue(new RCRetrofitCallback<RCRespone.NurseItemExeRecordInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.NurseItemExeRecordInfoRes itemRes) {
                // Helper.onSuccess(callback, itemRes.DATA);
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    delRealm(realm, P_NurseItemExeRecord.class);
                    for (P_NurseItemExeRecord itemExeRecord : itemRes.DATA) {
                        itemExeRecord.init(null);
                    }
                    realm.copyToRealmOrUpdate(itemRes.DATA, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }, () -> {
                    if (LogLevel.LOG1)
                        VLog.i("/NurseItem/GetNurseItemExeRecordListByOfficeID 成功数据快照更新成功");
                    if (LogLevel.LOG2) {
                        time[0] = SystemClock.uptimeMillis() - time[0];
                        VLog.i("/NurseItem/GetNurseItemExeRecordListByOfficeID 数据遍历时间 " + time[0]);
                    }
                }, onError -> {
                    if (LogLevel.LOG1)
                        VLog.i("/NurseItem/GetNurseItemExeRecordListByOfficeID 失败数据快照更新  " + onError.toString());
                });
            }
        });
        return call;
    }

    static public Call<RCRespone.DocAdviceInfoRes> QueryMedordByInhosId(String inhosid, int inhosTimes
            , String methodType, Callback<List<P_Advice>> callback) {
        Call<RCRespone.DocAdviceInfoRes> call = iClouder.QueryMedordByInhosId(inhosid, inhosTimes, Plat.OFFICEID, methodType);
        call.enqueue(new RCRetrofitCallback<RCRespone.DocAdviceInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.DocAdviceInfoRes itemRes) {
                if (callback != null)
                    callback.onSuccess(itemRes.DATA);
            }
        });
        return call;
    }

    static public Call<RCRespone.PatientAllSignDetailRecordInfoRes> GetAllSignsDetailRecord(String officeid, String inhosid
            , String StartTime, Callback callback) {
        Call<RCRespone.PatientAllSignDetailRecordInfoRes> call = iClouder.GetAllSignsDetailRecord(officeid, inhosid, StartTime);
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientAllSignDetailRecordInfoRes>(callback) {
            @Override
            public void afterSuccess(RCRespone.PatientAllSignDetailRecordInfoRes itemRes) {
                RCRespone.PatientAllSignDetailRecordInfoRes.Sub data = itemRes.DATA;
                final long[] time = {0};
                if (LogLevel.LOG2)
                    time[0] = SystemClock.uptimeMillis();
                if (data.Table != null) {
                    Plat.getRealm().executeTransactionAsync(realm -> {
                        realm.copyToRealmOrUpdate(data.Table, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                    }, () -> {
                        if (callback != null)
                            callback.onSuccess(null);
                        if (LogLevel.LOG1)
                            VLog.i("/Patient/GetAllSignsDetailRecord 成功数据快照更新成功");
                        if (LogLevel.LOG2) {
                            time[0] = SystemClock.uptimeMillis() - time[0];
                            VLog.i("/Patient/GetAllSignsDetailRecord 数据遍历时间 " + time[0]);
                        }
                    }, onError -> {
                        if (LogLevel.LOG1)
                            VLog.i("/Patient/GetAllSignsDetailRecord 失败数据快照更新  " + onError.toString());
                    });
                }
            }
        });
        return call;
    }

    static <T extends RealmModel> void delRealm(Realm realm, Class<T> clazz) {
        RealmResults<T> realmResults = realm.where(clazz).findAll();
        if (realmResults != null)
            realmResults.deleteAllFromRealm();
    }

    static int HTTP_REQUEST_TIMES = Integer.MIN_VALUE;//请求次数

    public static class ModelHttp {
        public static void refresh() {
            boolean startProfile = RCRetrofitCallback.startProfile((short) 23, new VoidCallback() {
                @Override
                public void onSuccess() {
                    if (LogLevel.LOG2)
                        VLog.i(Plat.BuildConfig.INIT_TAG, "------》onSuccess 基础网络请求成功 onSuccess");
                    if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE)
                        EventUtils.postEvent(new Event.AppInitErrorEvent(true));
                    HTTP_REQUEST_TIMES++;
                }

                @Override
                public void onFailure(Throwable t) {
                    if (LogLevel.LOG2)
                        VLog.i(Plat.BuildConfig.INIT_TAG, "------》onFailure 基础网络请求失败 onFailure");
                    if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE)
                        EventUtils.postEvent(new Event.AppInitErrorEvent(false));
                    HTTP_REQUEST_TIMES++;
                }
            });
            if (LogLevel.LOG2)
                VLog.i(Plat.BuildConfig.INIT_TAG, "------》 基础网络请求更新请求  " + startProfile);
            if (!startProfile)
                return;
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
            HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, "2018-12-01"),
                    null);


            HttpRestCloudService.findAllScheTypeByOfficeIDAllHaving(request, null);
            HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(request, null, null);

            HttpRestCloudService.findResponsibilityGroupByOfficeId(request, null);


            HttpRestCloudService.findNurseBedByOffice(request.officeID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE), null);

            HttpRestCloudService.findNursingDetailByOfficeID(request, null);
            HttpRestCloudService.getNurseItemExeRecordListByOfficeID(request, null);

            HttpRestCloudService.getAllBindInternetThingsPatient(request, null);
        }


    }
}
