package com.cheerslife.lib_common.io.clouds;


import android.os.Build;
import android.os.Environment;
import android.util.Log;
import android.util.Xml;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.ComCallback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.Manage;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.cheerslife.plat.pojos.own.patient.P_PatientDayListing;
import com.cheerslife.plat.pojos.own.patient.P_PatientTask;
import com.cheerslife.plat.pojos.own.place.P_Hospital;
import com.cheerslife.plat.pojos.own.place.P_Ward;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.services.AbsService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ToastUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.realm.ImportFlag;
import io.realm.Realm;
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

    //     static public IRestService initRestfulApi(String host) {
    //        return Plat.restfulService.createApi(host,IRestService.class);
    //    }
    static public IRestService initRestfulApi() {
        if (iClouder != null)
            return iClouder;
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
                    Log.i("HttpRestCloudService", e.getMessage());
                }
                return super.afterSuccess(result);
            }
        });

        return iClouder;
    }

    static public IRestService changeRestfulApi() {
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
                    Log.i("HttpRestCloudService", e.getMessage());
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

    synchronized static public Call<RCRespone.UpdatePatientStateRespone> AddOrUpdatePatientStatus(String inHosId, short inHosTimes
            , short status, Callback callback) {
        RCRequest.PatientStatusData data = new RCRequest.PatientStatusData(inHosId, inHosTimes, status);
        Call<RCRespone.UpdatePatientStateRespone> call = iClouder.AddOrUpdatePatientStatus(data);
        call.enqueue(new RCRetrofitCallback<RCRespone.UpdatePatientStateRespone>(callback) {
            @Override
            protected boolean afterSuccess(RCRespone.UpdatePatientStateRespone result) {
                if (result == null || !result.DATA) {
                    callback.onFailure(null);
                    return true;
                }
                return super.afterSuccess(result);
            }

            @Override
            protected void afterSuccessInTransaction(RCRespone.UpdatePatientStateRespone result, Realm realm) {
                P_PatientStat patientStat = realm.where(P_PatientStat.class).equalTo("InHosID", inHosId)
                        .equalTo("InHosTimes", inHosTimes)
                        .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
                patientStat.setStatus(status);
                realm.copyToRealmOrUpdate(patientStat, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    static public Call<RCRespone.GetIntroInfoRes> GetDisplayUrl_Bed(String screenType, String displayType,
                                                                    Callback<List<P_DoorIntro>> callback) {
        Call<RCRespone.GetIntroInfoRes> call = iClouder.GetDisplayUrl(screenType, displayType);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetIntroInfoRes itemRes, Realm realm) {
                initializeAndResetData(realm, P_DoorIntro.class, itemRes.DATA, null, null, null);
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
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    if (p_colorConfig != null) {
                        list.add(p_colorConfig);
                        p_colorConfig.init(null, entry.getKey());
                    }
                }
                realm.copyToRealmOrUpdate(list, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
            }
        });
        return call;
    }

    //    static Call<RCRespone.PatientsInfoRes> findPatients(RCRequest request, Callback<List<P_Patient>> callback) {
    //
    //        Call<RCRespone.PatientsInfoRes> call = iClouder.FindAllPatientsInfo(request.officeID);
    //        call.enqueue(new RCRetrofitCallback<RCRespone.PatientsInfoRes>(callback) {
    //            @Override
    //            public void afterSuccessInTransaction(RCRespone.PatientsInfoRes itemRes, Realm realm) {
    ////                doFalseAllRealm(realm, P_Patient.class);
    //                initializeAndResetData(realm, P_Patient.class, itemRes.DATA, null, null, null);
    //            }
    //        });
    //        return call;
    //    }

    //    static Call<RCRespone.PatientEventRes> findAllPatientsEvent(RCRequest request, Callback<List<P_PatientEvent>>
    //    callback) {
    //        Call<RCRespone.PatientEventRes> call = iClouder.FindAllPatientsEvent(request.officeID);
    //        call.enqueue(new RCRetrofitCallback<RCRespone.PatientEventRes>(callback) {
    //            @Override
    //            public void afterSuccessInTransaction(RCRespone.PatientEventRes itemRes, Realm realm) {
    //                initializeAndResetData(realm, P_PatientEvent.class, itemRes.DATA, null, null, new
    //                ComCallback<P_PatientEvent>() {
    //                    int index = 0;
    //
    //                    @Override
    //                    public void onComplete(P_PatientEvent result) {
    //                        result.init(null, itemRes.DATA, index);
    //                        index++;
    //                    }
    //                });
    //            }
    //        });
    //        return call;
    //    }


    static Call<RCRespone.DoorWayBedNoListInfoRes> FindDoorwayScreenBedNoList(Callback<List<P_DoorBed>> callback) {
        Call<RCRespone.DoorWayBedNoListInfoRes> call = iClouder.FindDoorwayScreenBedNoList(Plat.OFFICEID, Plat.WARDID);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoListInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.DoorWayBedNoListInfoRes result, Realm realm) {
                initializeAndResetData(realm, P_DoorBed.class, result.DATA, null, null, null);
            }
        });
        return call;
    }


    static Call<RCRespone.DoorWayBedNoInfoRes> GetBedInfo(Callback<List<P_DoorBed>> callback) {
        Call<RCRespone.DoorWayBedNoInfoRes> call = iClouder.GetBedInfo(Plat.OFFICEID, Plat.HISBEDNO);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.DoorWayBedNoInfoRes result, Realm realm) {
                P_DoorBed doorBed = result.DATA;
                if (doorBed == null || !Plat.BEDNO.equals(doorBed.getBedNO())) {
                    P_DoorBed doorBed1 = realm.where(P_DoorBed.class).equalTo("BedNO", Plat.BEDNO)
                            .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
                    if (doorBed1 != null) {
                        RealmObject.deleteFromRealm(doorBed1);
                    }
                } else {
                    doorBed.init(null);
                    realm.copyToRealmOrUpdate(doorBed, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }
            }
        });
        return call;
    }

    static Call<RCRespone.BedMatterListInfoRes> GetPatientMatters(Callback<List<P_PatientMatter>> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        File file = new File(Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator) + "cheers_config.xml");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("InHosID".equals(tag)) {
                        InHosID = xpp.nextText();
                    }
                    if ("InHosTimes".equals(tag)) {
                        InHosTimes = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        Call<RCRespone.BedMatterListInfoRes> call = iClouder.GetPatientMatters(Plat.OFFICEID,
                InHosID,
                InHosTimes);
        Log.e("aa", "GetPatientMatters: " + Plat.OFFICEID + "|" + InHosID + "|" + InHosTimes);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedMatterListInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.BedMatterListInfoRes result, Realm realm) {
                initializeAndResetData(realm, P_PatientMatter.class, result.DATA, null, null, null);
            }

        });
        return call;
    }

    public static Call<RCRespone.PatientCostRespone> GetPatientCost(Callback<P_PatientCost> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        File file = new File(Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator) + "cheers_config.xml");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("InHosID".equals(tag)) {
                        InHosID = xpp.nextText();
                    }
                    if ("InHosTimes".equals(tag)) {
                        InHosTimes = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        Call<RCRespone.PatientCostRespone> call = iClouder.GetPatientSpendVM(
                InHosID,
                InHosTimes);
        call.enqueue(new retrofit2.Callback<RCRespone.PatientCostRespone>() {
            @Override
            public void onResponse(Call<RCRespone.PatientCostRespone> call, Response<RCRespone.PatientCostRespone> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body().DATA);
                } else {
                    onFailure(null, new Throwable(response.body().MESSAGE));
                }
            }

            @Override
            public void onFailure(Call<RCRespone.PatientCostRespone> call, Throwable t) {
                callback.onFailure(t);
            }
        });
        return call;
    }

    public static Call<RCRespone.PatientDayListingRespone> GetPatientDayListing(String date,Callback<List<P_PatientDayListing>> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        File file = new File(Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator) + "cheers_config.xml");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("InHosID".equals(tag)) {
                        InHosID = xpp.nextText();
                    }
                    if ("InHosTimes".equals(tag)) {
                        InHosTimes = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        Call<RCRespone.PatientDayListingRespone> call = iClouder.GetPatientOneDayDetailList(Plat.OFFICEID,
                InHosID,
                InHosTimes, date);
        call.enqueue(new retrofit2.Callback<RCRespone.PatientDayListingRespone>() {
            @Override
            public void onResponse(Call<RCRespone.PatientDayListingRespone> call, Response<RCRespone.PatientDayListingRespone> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body().DATA);
                } else {
                    onFailure(null, new Throwable(response.body().MESSAGE));
                }
            }

            @Override
            public void onFailure(Call<RCRespone.PatientDayListingRespone> call, Throwable t) {
                callback.onFailure(t);
            }
        });
        return call;
    }

    public static Call<RCRespone.PatientTaskListRespone> GetPatientTaskList(Callback<List<P_PatientTask>> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        File file = new File(Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator) + "cheers_config.xml");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("InHosID".equals(tag)) {
                        InHosID = xpp.nextText();
                    }
                    if ("InHosTimes".equals(tag)) {
                        InHosTimes = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        Call<RCRespone.PatientTaskListRespone> call = iClouder.GetPatientTaskList(Plat.OFFICEID,
                InHosID,
                InHosTimes);
        call.enqueue(new retrofit2.Callback<RCRespone.PatientTaskListRespone>() {
            @Override
            public void onResponse(Call<RCRespone.PatientTaskListRespone> call, Response<RCRespone.PatientTaskListRespone> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body().DATA);
                } else {
                    onFailure(null, new Throwable(response.body().MESSAGE));
                }
            }

            @Override
            public void onFailure(Call<RCRespone.PatientTaskListRespone> call, Throwable t) {
                callback.onFailure(t);
            }
        });
        return call;
    }


    static Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(Callback<List<P_FindOfficeConfig>> callback) {
        Call<RCRespone.GetOfficeConfigRes> call = iClouder.FindOffice_ConfigByOfficeID(Plat.OFFICEID);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetOfficeConfigRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetOfficeConfigRes itemRes, Realm realm) {
                initializeAndResetData(realm, P_FindOfficeConfig.class, itemRes.DATA, null, null, null);
            }
        });
        return call;
    }

    static public Call<RCRespone.GetIntroInfoRes> GetDisplayUrl(String screenType, String displayType,
                                                                Callback<List<P_DoorIntro>> callback) {
        Call<RCRespone.GetIntroInfoRes> call = iClouder.GetDisplayUrl(screenType, displayType);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetIntroInfoRes itemRes, Realm realm) {
                initializeAndResetData(realm, P_DoorIntro.class, itemRes.DATA, null, null, null);
            }
        });
        return call;
    }

    static public Call<RCRespone.GetOfficeNavigationRes> GetOfficeNavigation(String officeID) {
        Call<RCRespone.GetOfficeNavigationRes> call = iClouder.GetOfficeNavigation(officeID);
        return call;
    }

    static Call<RCRespone.PatientStateRespone> GetPatientStatus(Callback<P_PatientMatter> callback) {
        String InHosId = null;
        int InHosTime = 0;
        File file = new File(Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator) + "cheers_config.xml");
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("InHosID".equals(tag)) {
                        InHosId = xpp.nextText();
                    }
                    if ("InHosTimes".equals(tag)) {
                        InHosTime = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                }
            }
        }
        Call<RCRespone.PatientStateRespone> call = iClouder.GetPatientStatus(Plat.OFFICEID,
                InHosId,
                InHosTime);
        String finalInHosId = InHosId;
        int finalInHosTime = InHosTime;
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientStateRespone>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.PatientStateRespone result, Realm realm) {
                P_PatientStat patientStat = result.DATA;
                if (patientStat == null || !finalInHosId.equals(patientStat.getInHosID())
                        || finalInHosTime != patientStat.getInHosTimes()) {
                    P_PatientStat doorBed1 = realm.where(P_PatientStat.class).equalTo("InHosID", finalInHosId)
                            .equalTo("InHosTimes", finalInHosTime)
                            .equalTo("OFFWARD", Plat.OFFICEID + Plat.WARDID).findFirst();
                    if (doorBed1 != null)
                        RealmObject.deleteFromRealm(doorBed1);
                } else {
                    patientStat.init(null);
                    realm.copyToRealmOrUpdate(patientStat, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                }
            }

        });
        return call;
    }

    /***数据源刷新+其他手动刷新*/

    private static <T extends IRealmData<F>, E extends IRealmData, F extends IRealmData> void initializeAndResetData(
            Realm realm,
            Class t_clazz, List<T> DATA,
            Class e_class, Class isFlag, ComCallback<T> callback) {
        if (t_clazz != null)
            Manage.Task_Class.add(t_clazz);
        if (e_class != null)
            Manage.Task_Class.add(e_class);
        if (isFlag != null)
            Manage.Task_Class.add(isFlag);
        if (DATA != null && DATA.size() > 0) {
            List<Integer> list = new ArrayList<>();
            List<Integer> list1 = new ArrayList<>();
            for (T type : DATA) {
                if (callback != null)
                    callback.onComplete(type);
                else
                    type.init(null);
                list.add(type.getUUID());
                T realmType = realm.copyToRealmOrUpdate(type, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                if (type.getSubItems() != null) {
                    for (F item : type.getSubItems()) {
                        item.init(null, type.getUUID());
                        list1.add(item.getUUID());
                        if (e_class == null) {
                            realm.copyToRealmOrUpdate(item, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                        } else {
                            F realmItem = realm.copyToRealmOrUpdate(item, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                            realmType.getRealmList().add(realmItem);
                        }
                    }
                }
            }
            Integer[] arrays = list.toArray(new Integer[list.size()]);
            if (arrays != null && arrays.length > 0) {
                RealmResults<T> tasks = realm.where(t_clazz).not().in("UUID", arrays).findAll();
                tasks.setNull("OFFWARD");
            }
            if (isFlag != null) {
                Integer[] arrays1 = list1.toArray(new Integer[list1.size()]);
                if (arrays1 != null && arrays1.length > 0) {
                    RealmResults<E> tasks = realm.where(isFlag).not().in("UUID", arrays1).findAll();
                    tasks.setNull("OFFWARD");
                }
            }
        } else {
            RealmResults tasks = realm.where(t_clazz).findAll();
            tasks.setNull("OFFWARD");
            if (e_class != null) {
                RealmResults resultsItem = realm.where(e_class).findAll();
                resultsItem.setNull("OFFWARD");
            }
        }
    }

    public static Set<Class> allRealmPojos = Sets.newHashSet();

    //    public static <T extends RealmModel> void doFalseAllRealm(Realm realm, Class<T> clazz) {
    //        allRealmPojos.add(clazz);
    //        RealmResults<T> realmResults = realm.where(clazz).findAll();
    //        realmResults.setBoolean("isNew", false);
    //    }

    public static int HTTP_REQUEST_TIMES = Integer.MIN_VALUE;//请求次数
    static int MIN = 5;
    static int MAX = MIN + 1;

    public static class ModelHttp {
        public static void refresh() {
            if (Plat.PlatConfig.DOOR) {
                MIN = 8;
                MAX = MIN + 1;
            }

            boolean startProfile;
            if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE) {
                startProfile = RCRetrofitCallback.startProfile(new short[MIN], new VoidCallback() {
                    @Override
                    public void onSuccess() {
                        if (LogLevel.LOG2)
                            VLog.e(Plat.PlatConfig.INIT_TAG, "------》onSuccess 基础网络请求成功 onSuccess");
                        VLog.e(Plat.PlatConfig.INIT_TAG, "RCRetrofitCallback.startProfile  callback onSuccess");
                        EventUtils.postEvent(new Event.AppHttpDataInitErrorEvent(true));
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        if (LogLevel.LOG2)
                            VLog.e(Plat.PlatConfig.INIT_TAG, "------》onFailure 基础网络请求失败 onFailure");
                        VLog.e(Plat.PlatConfig.INIT_TAG, "RCRetrofitCallback.startProfile  callback onFailure");
                        EventUtils.postEvent(new Event.AppHttpDataInitErrorEvent(false));
                    }
                });
            } else {
                startProfile = RCRetrofitCallback.startProfile(new short[MIN], null);
            }
            HTTP_REQUEST_TIMES++;
            if (LogLevel.LOG2)
                VLog.i(Plat.PlatConfig.INIT_TAG, "------》 基础网络请求更新请求  " + startProfile);
            if (!startProfile)
                return;
            synchronized (HttpRestCloudService.class) {
                RestfulService.Init_Request_Url.clear();
                RestfulService.Init_Request_Url.put("isALL", false);
                for (String url : RestfulService.Init_Request_Url.keySet()) {
                    RestfulService.Init_Request_Url.put(url, false);
                }
                RCRequest request = new RCRequest(Plat.OFFICEID);
                HttpRestCloudService.GetConfigInfo(null);
                if (Plat.PlatConfig.DOOR)
                    HttpRestCloudService.FindDoorwayScreenBedNoList(null);
                HttpRestCloudService.FindOffice_ConfigByOfficeID(null);
                if (!Plat.PlatConfig.DOOR)
                    HttpRestCloudService.GetBedInfo(null);
                if (!Plat.PlatConfig.DOOR)
                    HttpRestCloudService.GetPatientMatters(null);
                if (Plat.PlatConfig.DOOR) {
                    HttpRestCloudService.GetDisplayUrl("Doorway", "0", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "1", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "2", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "3", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "4", null);
                }
                if (!Plat.PlatConfig.DOOR)
                    HttpRestCloudService.GetPatientStatus(null);

                while (true) {
                    if (RestfulService.Init_Request_Url.size() > MAX) {
                        ToastUtils.showShort(new String("刷新出现错误呀 " + RestfulService.Init_Request_Url.size()));
                    }
                    if (RestfulService.Init_Request_Url.size() >= MAX) {
                        //                        if (HTTP_REQUEST_TIMES - 1 > Integer.MIN_VALUE)
                        //                            ToastUtils.showShort("刷新==" + RestfulService.Init_Request_Url.size());
                        RestfulService.Init_Request_Url.put("isALL", true);
                        break;
                    }
                }
            }
        }
    }
}
