package com.cheerslife.lib_common;

import com.cheerslife.lib_common.model.nursedoc.C_Group;
import com.cheerslife.lib_common.model.schedule.C_DaySchedule;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/3
 * des:
 */
public class Event {

    /**
     * app启动成功与否的问题
     */
    public static class AppInitErrorEvent {
        public boolean isSuccess;

        public AppInitErrorEvent(boolean isSuc) {
            isSuccess = isSuc;
        }
    }

    /**
     * 定时
     */
    public static class DateTimeEvent {
        public DateTimeEvent(String time) {
            this.time = time;
        }

        public String time;
    }


    public static class AllNurseEvent {
        public List<P_Nurse> p_nurses = Lists.newArrayList();

        public AllNurseEvent(List<P_Nurse> list) {
            p_nurses = list;
        }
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
}
