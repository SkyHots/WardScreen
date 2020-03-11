package com.cheerslife.lib_common.io.clouds;


import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.util.Log;
import android.util.Xml;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.Callback;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.Manage;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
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
import com.google.gson.Gson;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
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

    private static Disposable sSubscribe;

    @Override
    public void dispose() {
        super.dispose();
    }

    static private IRestService iClouder;

    static public IRestService getInstance() {
        return iClouder;
    }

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
                    callback.onSuccess(wards);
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
            protected void afterSuccessInTransaction(RCRespone.UpdatePatientStateRespone result) {
                P_PatientStat patientStat = MMKVUtils.readP_PatientStat();
                patientStat.setStatus(status);
                MMKVUtils.writeP_PatientStat(new Gson().toJson(patientStat));
            }
        });
        return call;
    }

    /*************以下是定时刷新使用***********/

    static Call<RCRespone.ConfigInfoRes> GetConfigInfo(Callback<List<P_ColorConfig>> callback) {
        Call<RCRespone.ConfigInfoRes> call = iClouder.GetConfigInfo();
        call.enqueue(new RCRetrofitCallback<RCRespone.ConfigInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.ConfigInfoRes itemRes) {
                Map<String, P_ColorConfig> map = itemRes.DATA;
                List<P_ColorConfig> list = Lists.newArrayList();
                for (Map.Entry entry : map.entrySet()) {
                    P_ColorConfig p_colorConfig = (P_ColorConfig) entry.getValue();
                    if (p_colorConfig != null) {
                        list.add(p_colorConfig);
                    }
                }
                MMKVUtils.writeP_ColorConfigList(new Gson().toJson(list));
                requestSuccess(call);
            }
        });
        return call;
    }

    private static void requestSuccess(Call call) {
        String url = call.request().url().toString();
        RestfulService.Init_Request_Url.put(url, true);
        if (LogLevel.LOG2)
            VLog.i("20200223", url + "-------------------");
    }


    static Call<RCRespone.DoorWayBedNoListInfoRes> FindDoorwayScreenBedNoList(Callback<List<P_DoorBed>> callback) {
        Call<RCRespone.DoorWayBedNoListInfoRes> call = iClouder.FindDoorwayScreenBedNoList(Plat.OFFICEID, Plat.WARDID);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoListInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.DoorWayBedNoListInfoRes result) {
                MMKVUtils.writeP_DoorBed2(new Gson().toJson(result.DATA));
                requestSuccess(call);
            }
        });
        return call;
    }


    static Call<RCRespone.DoorWayBedNoInfoRes> GetBedInfo(Callback<List<P_DoorBed>> callback) {
        Call<RCRespone.DoorWayBedNoInfoRes> call = iClouder.GetBedInfo(Plat.OFFICEID, Plat.HISBEDNO);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.DoorWayBedNoInfoRes result) {
                P_DoorBed doorBed = result.DATA;
                if (doorBed == null || !Plat.BEDNO.equals(doorBed.getBedNO())) {
                    doorBed = new P_DoorBed();
                }
                MMKVUtils.writeP_DoorBed(new Gson().toJson(doorBed));
                requestSuccess(call);
            }
        });
        return call;
    }

    public static Call<RCRespone.BedMatterListInfoRes> GetPatientMatters(Callback<List<P_PatientMatter>> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
        if (doorBed != null && doorBed.getPatientInfo() != null) {
            InHosID = doorBed.getPatientInfo().getInHosID();
            InHosTimes = (short) doorBed.getPatientInfo().getInHosTimes();
        } else {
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
        }

        Call<RCRespone.BedMatterListInfoRes> call = iClouder.GetPatientMatters(Plat.OFFICEID,
                InHosID, InHosTimes);
        Log.e("aa", "GetPatientMatters: " + Plat.OFFICEID + "|" + InHosID + "|" + InHosTimes);
        call.enqueue(new RCRetrofitCallback<RCRespone.BedMatterListInfoRes>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.BedMatterListInfoRes result) {
                MMKVUtils.writeP_PatientMatter(new Gson().toJson(result.DATA));
                requestSuccess(call);
            }

        });
        return call;
    }

    public static Call<RCRespone.PatientCostRespone> GetPatientCost(Callback<P_PatientCost> callback) {
        P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
        String InHosID = "";
        short InHosTimes = 0;

        if (doorBed != null && doorBed.getPatientInfo() != null) {
            InHosID = doorBed.getPatientInfo().getInHosID();
            InHosTimes = (short) doorBed.getPatientInfo().getInHosTimes();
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

    public static Call<RCRespone.PatientDayListingRespone> GetPatientDayListing(String date,
                                                                                Callback<List<P_PatientDayListing>> callback) {
        P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
        String InHosID = "";
        short InHosTimes = 0;
        if (doorBed != null && doorBed.getPatientInfo() != null) {
            InHosID = doorBed.getPatientInfo().getInHosID();
            InHosTimes = (short) doorBed.getPatientInfo().getInHosTimes();
        }
        Call<RCRespone.PatientDayListingRespone> call = iClouder.GetPatientOneDayDetailList(Plat.OFFICEID,
                InHosID,
                InHosTimes, date);
        call.enqueue(new retrofit2.Callback<RCRespone.PatientDayListingRespone>() {
            @Override
            public void onResponse(Call<RCRespone.PatientDayListingRespone> call,
                                   Response<RCRespone.PatientDayListingRespone> response) {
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
        P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
        String InHosID = "";
        short InHosTimes = 0;
        if (doorBed != null && doorBed.getPatientInfo() != null) {
            InHosID = doorBed.getPatientInfo().getInHosID();
            InHosTimes = (short) doorBed.getPatientInfo().getInHosTimes();
        }
        Call<RCRespone.PatientTaskListRespone> call = iClouder.GetPatientTaskList(Plat.OFFICEID,
                InHosID,
                InHosTimes);
        call.enqueue(new retrofit2.Callback<RCRespone.PatientTaskListRespone>() {
            @Override
            public void onResponse(Call<RCRespone.PatientTaskListRespone> call,
                                   Response<RCRespone.PatientTaskListRespone> response) {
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


    public static Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(Callback<List<P_FindOfficeConfig>> callback) {
        Call<RCRespone.GetOfficeConfigRes> call = iClouder.FindOffice_ConfigByOfficeID(Plat.OFFICEID);
        call.enqueue(new retrofit2.Callback<RCRespone.GetOfficeConfigRes>() {
            @Override
            public void onResponse(Call<RCRespone.GetOfficeConfigRes> call, Response<RCRespone.GetOfficeConfigRes> response) {
                MMKVUtils.writeP_FindOfficeConfigList(new Gson().toJson(response.body().DATA));
                requestSuccess(call);
            }

            @Override
            public void onFailure(Call<RCRespone.GetOfficeConfigRes> call, Throwable t) {
                Log.e("a", "onFailure: ");
                Log.e("zz", "onFailure: ");
            }
        });
        return call;
    }

    static public Call<RCRespone.GetIntroInfoRes> GetDisplayUrl(String screenType, String displayType,
                                                                Callback<List<P_DoorIntro>> callback) {
        Call<RCRespone.GetIntroInfoRes> call = iClouder.GetDisplayUrl(screenType, displayType);
        call.enqueue(new RCRetrofitCallback<RCRespone.GetIntroInfoRes>(callback) {
            @Override
            public void afterSuccessInTransaction(RCRespone.GetIntroInfoRes itemRes) {
                // : 2020/2/20 这里需要缓存界面的url
                MMKVUtils.writeP_DoorIntroList(displayType, new Gson().toJson(itemRes.DATA));
                requestSuccess(call);
            }
        });
        return call;
    }

    static public Call<RCRespone.GetOfficeNavigationRes> GetOfficeNavigation(String officeID) {
        Call<RCRespone.GetOfficeNavigationRes> call = iClouder.GetOfficeNavigation(officeID);
        return call;
    }

    static Call<RCRespone.PatientStateRespone> GetPatientStatus(Callback<P_PatientMatter> callback) {
        String InHosID = null;
        int InHosTimes = 0;
        P_DoorBed doorBed = MMKVUtils.readP_DoorBed();
        if (doorBed != null && doorBed.getPatientInfo() != null) {
            InHosID = doorBed.getPatientInfo().getInHosID();
            InHosTimes = (short) doorBed.getPatientInfo().getInHosTimes();
        } else {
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
            } catch (XmlPullParserException | IOException e) {
                e.printStackTrace();
            } finally {
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        Call<RCRespone.PatientStateRespone> call = iClouder.GetPatientStatus(Plat.OFFICEID,
                InHosID,
                InHosTimes);
        String finalInHosId = InHosID;
        int finalInHosTime = InHosTimes;
        call.enqueue(new RCRetrofitCallback<RCRespone.PatientStateRespone>(callback) {
            @Override
            protected void afterSuccessInTransaction(RCRespone.PatientStateRespone result) {
                P_PatientStat patientStat = result.DATA;
                if (patientStat == null || !finalInHosId.equals(patientStat.getInHosID())
                        || finalInHosTime != patientStat.getInHosTimes()) {
                    patientStat = new P_PatientStat();
                }
                MMKVUtils.writeP_PatientStat(new Gson().toJson(result.DATA));
                requestSuccess(call);
            }

        });
        return call;
    }

    public static int HTTP_REQUEST_TIMES = Integer.MIN_VALUE;//请求次数
    static int MIN = 5;
    static int MAX = MIN + 1;

    private static boolean flagPost = false;
    private static boolean flagPostBedData = false;
    private static boolean flagPostDoorData = false;

    public static class ModelHttp {

        static Handler sHandler = new Handler();

        public static boolean IS_REFRESH = false;

        public static void refresh() {
            flagPost = false;
            flagPostBedData = false;
            flagPostDoorData = false;

            IS_REFRESH = true;
            if (Plat.PlatConfig.DOOR) {
                MIN = 8;
                MAX = MIN + 1;
            }

            boolean startProfile;
            if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE) {
                startProfile = RCRetrofitCallback.startProfile(new short[MIN], new VoidCallback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onFailure(Throwable t) {
                        if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE+1) {
                            if (!flagPost) {
                                flagPost = true;
                                EventUtils.postEvent(new Event.AppHttpDataInitErrorEvent(false));
                            }
                        }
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

                HttpRestCloudService.GetConfigInfo(null);
                HttpRestCloudService.FindOffice_ConfigByOfficeID(null);
                if (Plat.PlatConfig.DOOR) {
                    HttpRestCloudService.FindDoorwayScreenBedNoList(null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "0", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "1", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "2", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "3", null);
                    HttpRestCloudService.GetDisplayUrl("Doorway", "4", null);
                } else {
                    HttpRestCloudService.GetBedInfo(null);
                    HttpRestCloudService.GetPatientMatters(null);
                    HttpRestCloudService.GetPatientStatus(null);
                }


                if (sSubscribe != null && !sSubscribe.isDisposed()) {
                    sSubscribe.dispose();
                    sSubscribe = null;
                }
                sSubscribe = Observable.interval(0, 2, TimeUnit.SECONDS).subscribe(new Consumer<Long>() {

                    @Override
                    public void accept(Long aLong) {
                        if (RestfulService.Init_Request_Url.size() > MAX) {
                            IS_REFRESH = false;
                            ToastUtils.showShort("刷新出现错误呀 " + RestfulService.Init_Request_Url.size());
                        } else if (RestfulService.Init_Request_Url.size() == MAX) {
                            IS_REFRESH = false;
                            RestfulService.Init_Request_Url.put("isALL", true);
                            boolean flag = true;
                            for (Boolean success : RestfulService.Init_Request_Url.values()) {
                                if (!success) {
                                    flag = false;
                                }
                            }

                            if (flag) {
                                if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE + 1) {
                                    if (!flagPost) {
                                        flagPost = true;
                                        sHandler.removeCallbacksAndMessages(null);
                                        ToastUtils.showShort("初始化数据成功！");
                                        EventUtils.postEvent(new Event.AppHttpDataInitErrorEvent(true));
                                    }
                                } else {
                                    // : 2020/2/23 这里发送event更新界面的数据
                                    //  VLog.e("刷新成功！！！！！！！！！！！");
                                    if (!Plat.PlatConfig.DOOR) {
                                        if (!flagPostBedData) {
                                            flagPostBedData = true;
                                            EventUtils.postEvent(new Event.PatientInfoAndPatientEvent());
                                        }
                                    } else {
                                        if (!flagPostDoorData) {
                                            flagPostDoorData = true;
                                            EventUtils.postEvent(new Event.DoorInfoAndDoorEvent());
                                        }
                                    }
                                }
                            } else {
                                if (HTTP_REQUEST_TIMES == Integer.MIN_VALUE + 1) {
                                    sHandler.postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (!flagPost) {
                                                flagPost = true;
                                                EventUtils.postEvent(new Event.AppHttpDataInitErrorEvent(false));
                                                sHandler.removeCallbacksAndMessages(null);
                                            }
                                        }
                                    }, 8000);
                                } else {
                                    // TODO: 2020/2/24 轮询失败暂时不处理直接使用以前缓存的数据

                                }
                            }
                        }
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) {
                        LogFile.saveLog(throwable.getMessage(), false);
                    }
                });


            }

        }
    }
}
