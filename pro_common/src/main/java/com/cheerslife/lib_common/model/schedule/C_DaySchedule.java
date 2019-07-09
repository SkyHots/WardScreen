package com.cheerslife.lib_common.model.schedule;

import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.LinkedList;
import java.util.TreeMap;

/**
 * Author:rent
 * date:2018/12/12
 * des:
 */
public class C_DaySchedule {
    public TreeMap<String, BanCi> banCiTreeMap = Maps.newTreeMap();
    public BanCi smallBanCi = new BanCi();
    public BanCi bigBanCi = new BanCi();

    public static class BanCi {
        public P_ScheduleType schedulingInfo;
        public LinkedList<P_Nurse> nurses = Lists.newLinkedList();
        public LinkedList<P_Bed> beds = Lists.newLinkedList();
    }
}
