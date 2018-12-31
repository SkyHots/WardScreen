package com.cheerslife.tv.pro_scheduling.pojos;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.lib_common.model.schedule.C_DaySchedule;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityBedRelation;
import com.cheerslife.plat.pojos.own.schedule.P_ResponsibilityGroup;
import com.cheerslife.plat.pojos.own.schedule.P_ScheduleType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.LinkedList;
import java.util.TreeMap;

/**
 * Author:rent
 * date:2018/12/11
 * des:
 */
public class DaySchedule {

    public TreeMap<String, DaySchedule.BanCi> banCiTreeMap = Maps.newTreeMap();
    public DaySchedule.BanCi smallBanCi = new BanCi();
    public DaySchedule.BanCi bigBanCi = new BanCi();


    //班次
    public static class BanCi implements Initialization {
        public P_ScheduleType schedulingInfo;
        public LinkedList<P_Nurse> nurses = Lists.newLinkedList();
        public LinkedList<P_Bed> beds = Lists.newLinkedList();

        @Override
        public void init(Context cx, Object... params) {
            if (schedulingInfo == null)
                return;
            P_ResponsibilityGroup groups = Plat.getRealm().where(P_ResponsibilityGroup.class).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("ResponsibilityID", schedulingInfo.getResponsibilityID()).equalTo("isNew",true).findFirst();
            if (groups != null && groups.getBedRelationList() != null) {
                for (P_ResponsibilityBedRelation bedRelation : groups.getBedRelationList()) {
                    P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo()).equalTo("isNew",true)
                            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                    if (bed != null)
                        beds.add(bed);
                }
            }
            P_BedSort.sort(beds);
        }
    }


    public C_DaySchedule clone() {
        C_DaySchedule c_daySchedule = new C_DaySchedule();
        for (String key : banCiTreeMap.keySet()) {
            if (banCiTreeMap.get(key) != null) {
                DaySchedule.BanCi temp = banCiTreeMap.get(key);
                C_DaySchedule.BanCi banCi = new C_DaySchedule.BanCi();
                banCi.schedulingInfo = temp.schedulingInfo;
                banCi.beds = temp.beds;
                banCi.nurses = temp.nurses;
                c_daySchedule.banCiTreeMap.put(key, banCi);
            }
        }

        DaySchedule.BanCi small = smallBanCi;
        if (small != null) {
            C_DaySchedule.BanCi banCi = new C_DaySchedule.BanCi();
            banCi.schedulingInfo = small.schedulingInfo;
            banCi.beds = small.beds;
            banCi.nurses = small.nurses;
            c_daySchedule.smallBanCi = banCi;
        }
        DaySchedule.BanCi big = bigBanCi;
        if (big != null) {
            C_DaySchedule.BanCi banCi = new C_DaySchedule.BanCi();
            banCi.schedulingInfo = big.schedulingInfo;
            banCi.beds = big.beds;
            banCi.nurses = big.nurses;
            c_daySchedule.bigBanCi = banCi;
        }
        return c_daySchedule;
    }
}
