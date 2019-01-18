package com.cheerslife.lib_common.utils;

import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;

import java.util.LinkedList;

/**
 * Author:rent
 * date:2018/12/7
 * des: 床号排序公共
 */
public class P_BedSort {


    /**
     * 病人根据床号排序
     */
    public static LinkedList<P_Patient> sortByPBed(LinkedList<P_Patient> p_patients) {
        long time = System.currentTimeMillis();
        p_patients.sort((o1, o2) -> {
            P_Bed p_bed_o1 = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", o1.getBedNO()).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true)
                    .findFirst();
            P_Bed p_bed_o2 = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", o2.getBedNO()).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true)
                    .findFirst();
            return sort2Bed(p_bed_o1, p_bed_o2);
        });
        if (LogLevel.LOG3)
            Log.i(P_BedSort.class.getSimpleName(), System.currentTimeMillis() - time + "");
        return p_patients;
    }


    /**
     * 排序
     */
    public static void sort(LinkedList<P_Bed> beds) {
        beds.sort(P_BedSort::sort2Bed);
    }


    public static int sort2Bed(P_Bed p_bed_o1, P_Bed p_bed_o2) {
        if (p_bed_o1 != null && p_bed_o2 != null) {
            if (p_bed_o1.getOrder() > p_bed_o2.getOrder()) {
                return 1;
            } else if (p_bed_o1.getOrder() < p_bed_o2.getOrder()) {
                return -1;
            } else {
                if (p_bed_o1.getOrderindex() > p_bed_o2.getOrderindex()) {
                    return 1;
                } else if (p_bed_o1.getOrderindex() < p_bed_o2.getOrderindex()) {
                    return -1;
                } else {
                    return 0;
                }
            }
        } else {
            if (p_bed_o1 == null)
                return -1;
        }
        return 1;
    }
}
