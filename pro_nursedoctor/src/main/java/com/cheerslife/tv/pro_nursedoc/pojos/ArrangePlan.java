package com.cheerslife.tv.pro_nursedoc.pojos;

import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.text.ParseException;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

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

        public DayPlan(int year, int month, int day) {
            String dd = year + "-" + month + "-" + day;
            P_ThreePlanSchedule schedule = new P_ThreePlanSchedule();
            try {
                schedule.setAppDate(TimeUtils.SDF_DATE.parse(dd));
            } catch (ParseException e) {
            }
            schedule.setScheduling("");
            schedule.setScheColor("");
            this.schedule = schedule;
            this.month = month;
            this.day = day;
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
                    continue;
                }
            }
            dayPlans.add(new DayPlan(schedule.get(i)));
        }
        Date date = dayPlans.get(0).schedule.getAppDate();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int mo = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);
        int monthAmount = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        List<DayPlan> newPlans = Lists.newArrayList();
        for (int index = 0; index < dayPlans.size(); index++) {
            int nextDay = 0;
            if (dayPlans.size() == index + 1) {
                nextDay = monthAmount;
            } else {
                nextDay = dayPlans.get(index + 1).day;
            }
            int curDay = dayPlans.get(index).day;
            if (index == 0 && curDay > 1) {
                int n = 1;
                while (n < curDay) {
                    newPlans.add(new DayPlan(year, mo, n));
                    n++;
                }
            }
            newPlans.add(dayPlans.get(index));
            int n = curDay + 1;
            while (n < nextDay) {
                newPlans.add(new DayPlan(year, mo, n));
                n++;
            }
            if (dayPlans.size() == index + 1) {
                if (nextDay != curDay) {
                    newPlans.add(new DayPlan(year, mo, nextDay));
                }
            }
        }
        dayPlans.clear();
        dayPlans.addAll(newPlans);
    }

    public ArrangePlan() {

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
        });//yyyy-MM-dd
        LinkedHashMap<String, List<P_ThreePlanSchedule>> map = Maps.newLinkedHashMap();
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



