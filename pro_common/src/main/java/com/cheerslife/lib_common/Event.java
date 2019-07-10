package com.cheerslife.lib_common;

import com.cheerslife.lib_common.model.nursedoc.C_Group;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.lib_common.model.schedule.C_DaySchedule;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientCost;
import com.google.common.collect.Lists;

import java.util.List;

import io.realm.OrderedCollectionChangeSet;

/**
 * Author:rent
 * date:2018/11/3
 * des:
 */
public class Event {

    /**
     * app启动成功与否的问题
     */
    public static class AppHttpDataInitErrorEvent {
        public boolean isSuccess;

        public AppHttpDataInitErrorEvent(boolean isSuc) {
            isSuccess = isSuc;
        }
    }

    public static class AppInitEvent {

        public AppInitEvent() {
        }
    }

    public static class HttpRefreshEvent {
        public HttpRefreshEvent() {
        }
    }

    /**
     * 秒定时
     */
    public static class DateTimeEvent {
        public DateTimeEvent(String time) {
            this.time = time;
        }

        public String time;
    }

    /**
     * 分钟定时
     */
    public static class MinuteTimeEvent {
        public MinuteTimeEvent(String time) {
            this.time = time;
        }

        public String time;
    }

    //当天责任分组信息
    public static class DutyGroupEvent {
        public C_DaySchedule c_daySchedule = new C_DaySchedule();

        public DutyGroupEvent(C_DaySchedule c_daySchedule) {
            this.c_daySchedule = c_daySchedule;
        }
    }

    //当天管床护士分组信息
    public static class NurseGroupEvent {
        public List<C_Group> c_group;

        public NurseGroupEvent(List<C_Group> c_group) {
            this.c_group = c_group;
        }
    }

    //锁屏屏保事件
    public static class ScreenLockEvent {
        public short lock = 0;//0 是30分钟锁屏  ，1   00:00点12：00点屏保事件

        public ScreenLockEvent(short lock) {
            this.lock = lock;
        }
    }

    public static class PatientInfoAndPatientEvent{

    }



}
