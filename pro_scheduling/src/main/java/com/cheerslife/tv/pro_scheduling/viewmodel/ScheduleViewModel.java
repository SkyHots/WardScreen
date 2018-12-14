package com.cheerslife.tv.pro_scheduling.viewmodel;

import android.app.Application;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityBedRelation;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityGroup;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.cheerslife.plat.pojos.own.schedule.P_SchedulingInfo;
import com.cheerslife.tv.pro_scheduling.pojos.DaySchedule;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Date;
import java.util.EventListener;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import io.realm.RealmChangeListener;
import io.realm.RealmResults;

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


    public AbsMutableLiveData<DaySchedule> dayLiveData = new AbsMutableLiveData<DaySchedule>();
    RealmResults<P_SchedulingInfo> schedulingInfos;

    // date  yyyy-MM-dd 类型
    public AbsMutableLiveData getDayLiveData(String date) {
        if (StringUtils.isBlank(date) || TimeUtils.getNowTimeToString(TimeUtils.SDF_DATE).equals(date)) {
            schedulingInfos = Plat.getRealm().where(P_SchedulingInfo.class).equalTo("OfficeID", Plat.OFFICEID).findAllAsync();
            schedulingInfos.removeAllChangeListeners();
            schedulingInfos.addChangeListener(p_schedulingInfos -> {
                if (p_schedulingInfos != null) {
                    DaySchedule daySchedule = fillDayData(p_schedulingInfos);
                    dayLiveData.postValue(daySchedule);
                    EventUtils.postEvent(new Event.DutyGroupEvent(daySchedule.clone()));
                } else {
                    DaySchedule daySchedule = new DaySchedule();
                    dayLiveData.postValue(daySchedule);
                    EventUtils.postEvent(new Event.DutyGroupEvent(daySchedule.clone()));
                }
            });
        } else {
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
        }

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
                    .equalTo("OfficeID", Plat.OFFICEID).findFirst();
            if (scheduleType != null) {
                DaySchedule.BanCi banCi;
                String typeName = scheduleType.getTypeName();
                if ("白班".equals(typeName)) {
                    if (banCiTreeMap.containsKey(scheduleType.getScheName())) {
                        banCi = banCiTreeMap.get(scheduleType.getScheName());
                    } else {
                        banCi = new DaySchedule.BanCi();
                        banCi.schedulingInfo = scheduleType;
                        banCiTreeMap.put(scheduleType.getScheName(), banCi);
                    }
                    P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                    if (nurse != null)
                        banCi.nurses.add(nurse);
                } else if ("晚班".equals(typeName)) {
                    if ("小夜".equals(scheduleType.getScheName())) {
                        P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                                .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                        if (nurse != null) {
                            smallBanCi.schedulingInfo = scheduleType;
                            smallBanCi.nurses.add(nurse);
                        }
                    } else if ("大夜".equals(scheduleType.getScheName())) {
                        P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", info.getUserID())
                                .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                        if (nurse != null) {
                            BigBanCi.schedulingInfo = scheduleType;
                            BigBanCi.nurses.add(nurse);
                        }
                    }
                }
                for (DaySchedule.BanCi banCi1 : daySchedule.banCiTreeMap.values()) {
                    banCi1.init(null, scheduleType);
                }
                daySchedule.smallBanCi.init(null, scheduleType);
                daySchedule.bigBanCi.init(null, scheduleType);
            }
        }


        return daySchedule;
    }
//    P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo())
//            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
}
