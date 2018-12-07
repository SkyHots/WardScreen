package com.cheerslife.tv.pro_nursedoc.pojos;

import com.google.common.collect.Lists;

import java.util.List;
import java.util.Random;

/**
 * Author:rent
 * date:2018/11/23
 * des:
 */
public class ArrangePlan {
    public class DayPlan {
        public String format;
        public int day;
        public int month;
        public List<String> plans = Lists.newArrayList();
        public int pos = 0;

        public DayPlan(int m) {
            month = m;
        }

        DayPlan(int day, int month) {
            this.month = month;
            this.format = "2018-" + month + "-" + day;
            this.day = day;
            Random random = new Random();
            switch (random.nextInt(6)) {
                case 1:
                    plans.add("A2");
                    break;
                case 2:
                    plans.add("休息");
                    break;
                case 3:
                    plans.add("进修");
                    break;
                case 4:
                    plans.add("A1");
                    break;
                case 5:
                    plans.add("主班");
                    break;
                case 0:
                    plans.add("P 主班");
                    break;
                default:
                    break;
            }
        }
    }

    public String month;
    public List<DayPlan> dayPlans = Lists.newArrayList();

    public ArrangePlan(String month) {
        this.month = month;
        int size = 31;
        if ("11".equalsIgnoreCase(month))
            size = 30;
        for (int i = 1; i <= size; i++) {
            dayPlans.add(new DayPlan(i, Integer.parseInt(month)));
        }
    }

    public String getFormat(int index) {
        return "2018-" + month + "-" + dayPlans.get(index).day;
    }

}



