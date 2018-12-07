package com.cheerslife.tv.pro_nursedoc.pojos;

<<<<<<< HEAD
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Random;
=======
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7

/**
 * Author:rent
 * date:2018/11/23
 * des:
 */
public class ArrangePlan {
    public class DayPlan {
        public int day;
        public int month;
        public Map<String, String> plans = Maps.newHashMap();
        public int pos = 0;
        public P_ThreePlanSchedule schedule;

        public DayPlan(P_ThreePlanSchedule schedule) {
            this.schedule = schedule;
            this.month = Integer.parseInt(TimeUtils.SDF_MM.format(schedule.getAppDate()));
            this.day = Integer.parseInt(TimeUtils.SDF_dd.format(schedule.getAppDate()));
            plans.put(schedule.getScheduling(), schedule.getScheColor());
        }
        public DayPlan(int month) {
            this.month = month;
        }

        void add(P_ThreePlanSchedule schedule) {
            plans.put(schedule.getScheduling(), schedule.getScheColor());
        }

    }

    public String month;
    public List<DayPlan> dayPlans = Lists.newArrayList();

    public ArrangePlan(String month, List<P_ThreePlanSchedule> schedule) {
        this.month = month;
        for (int i = 0; i < schedule.size(); i++) {
            if (i != 0) {
                if (schedule.get(i - 1).getAppDate().getTime() == schedule.get(i).getAppDate().getTime()) {
                    DayPlan dayPlan = dayPlans.get(dayPlans.size() - 1);
                    dayPlan.add(schedule.get(i));
                    return;
                }
            }
            dayPlans.add(new DayPlan(schedule.get(i)));
        }

    }

    public ArrangePlan(){

    }

    public static List<ArrangePlan> setPatientPlan(List<P_ThreePlanSchedule> data) {
        data.sort((o1, o2) -> {
            if (o1 == null || o2 == null)
                return 0;
            if (o1.getAppDate().getTime() > o2.getAppDate().getTime())
                return 1;
            else if (o1.getAppDate().getTime() < o2.getAppDate().getTime())
                return -1;
            else {
                if (o1.getOrderIndex() > o2.getOrderIndex())
                    return 1;
                else
                    return -1;
            }
        });
        TreeMap<String, List<P_ThreePlanSchedule>> map = Maps.newTreeMap();
        for (P_ThreePlanSchedule schedule : data) {
            String date = TimeUtils.SDF_MM.format(schedule.getAppDate());
            if (!map.containsKey(date)) {
                List<P_ThreePlanSchedule> list = Lists.newLinkedList();
                map.put(date, list);
            }
            List<P_ThreePlanSchedule> list = map.get(date);
            list.add(schedule);
        }
        List<ArrangePlan> list = Lists.newLinkedList();
        for (String key : map.keySet()) {
            List<P_ThreePlanSchedule> schedules = map.get(key);
            ArrangePlan plan = new ArrangePlan(key, schedules);
            list.add(plan);
        }
        return list;
    }

    public String getFormat(int index) {
        return "2018-" + month + "-" + dayPlans.get(index).day;
    }

}



