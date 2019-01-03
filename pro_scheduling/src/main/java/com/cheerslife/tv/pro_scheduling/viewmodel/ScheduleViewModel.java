package com.cheerslife.tv.pro_scheduling.viewmodel;

import android.app.Application;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityBedRelation;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityGroup;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.cheerslife.plat.pojos.own.schedule.P_SchedulingInfo;
import com.cheerslife.plat.pojos.own.schedule.P_WeekSchedule;
import com.cheerslife.tv.pro_scheduling.pojos.DaySchedule;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.Date;
import java.util.EventListener;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import io.realm.RealmChangeListener;
import io.realm.RealmResults;
import retrofit2.Call;

/**
 * Author:rent
 * date:2018/12/11
 * des:
 */
public class ScheduleViewModel extends AbsAndroidViewModel {
    public ScheduleViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
    }

    @Override
    public void init(Context cx, Object... params) {
    }


    private AbsMutableLiveData<DaySchedule> dayLiveData = new AbsMutableLiveData<DaySchedule>();
    RealmResults<P_SchedulingInfo> schedulingInfos;

    private AbsMutableLiveData<List<P_WeekSchedule>> weekLiveData = new AbsMutableLiveData<List<P_WeekSchedule>>();

    public AbsMutableLiveData<List<P_WeekSchedule>> getWeekLiveData(short querytype,@NonNull String startDateTime,@NonNull String endDateTime) {
        HttpRestCloudService.FindSchedulingRecordVMs(querytype, new Callback<List<P_WeekSchedule>>() {
            @Override
            public void onSuccess(List<P_WeekSchedule> p_weekSchedules) {
                weekLiveData.postValue(p_weekSchedules);
            }

            @Override
            public void onFailure(Throwable t) {
                List<P_WeekSchedule> schedule = new ArrayList<>();
                weekLiveData.postValue(schedule);
            }
        },startDateTime,endDateTime);
        return weekLiveData;
    }

    // date  yyyy-MM-dd 类型
    public AbsMutableLiveData<DaySchedule> getDayLiveData(String date) {

        HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(new RCRequest(Plat.OFFICEID), date, new Callback<List<P_SchedulingInfo>>() {
            @Override
            public void onSuccess(List<P_SchedulingInfo> p_schedulingInfos) {
                dayLiveData.postValue(fillDayData(p_schedulingInfos));
            }

            @Override
            public void onFailure(Throwable t) {
                DaySchedule daySchedule = new DaySchedule();
                dayLiveData.postValue(daySchedule);
            }

        });
        return dayLiveData;
    }


    private DaySchedule fillDayData(List<P_SchedulingInfo> p_schedulingInfos) {

        TreeMap<String, DaySchedule.BanCi> banCiTreeMap = Maps.newTreeMap();
        DaySchedule.BanCi smallBanCi = new DaySchedule.BanCi(), BigBanCi = new DaySchedule.BanCi();
        DaySchedule daySchedule = new DaySchedule();
        daySchedule.banCiTreeMap = banCiTreeMap;
        daySchedule.smallBanCi = smallBanCi;
        daySchedule.bigBanCi = BigBanCi;


        for (P_SchedulingInfo info : p_schedulingInfos) {
            P_ScheduleType scheduleType = Plat.getRealm().where(P_ScheduleType.class).equalTo("ScheTypeID", info.getScheTypeID())
                    .equalTo("isNew", true)
                    .equalTo("OfficeID", Plat.OFFICEID).findFirst();

            if (scheduleType != null) {
                DaySchedule.BanCi banCi;

                String typeName = scheduleType.getScheduleType();
                if ("A".equalsIgnoreCase(typeName)) {
                    if (banCiTreeMap.containsKey(scheduleType.getScheName())) {
                        banCi = banCiTreeMap.get(scheduleType.getScheName());
                    } else {
                        banCi = new DaySchedule.BanCi();
                        banCi.schedulingInfo = scheduleType;
                        banCiTreeMap.put(scheduleType.getScheName(), banCi);
                    }
                    P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                            .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                    if (nurse != null)
                        banCi.nurses.add(nurse);
                } else if ("P".equalsIgnoreCase(typeName)) {
                    P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                    if (nurse != null) {
                        smallBanCi.schedulingInfo = scheduleType;
                        smallBanCi.nurses.add(nurse);
                    }
                } else if ("N".equalsIgnoreCase(typeName)) {
                    P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                    if (nurse != null) {
                        BigBanCi.schedulingInfo = scheduleType;
                        BigBanCi.nurses.add(nurse);
                    }
                }
            }

        }
        for (DaySchedule.BanCi banCi1 : daySchedule.banCiTreeMap.values()) {
            banCi1.init(null);
        }
        daySchedule.smallBanCi.init(null);
        daySchedule.bigBanCi.init(null);

        return daySchedule;
    }
//    P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo())
//            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
}
