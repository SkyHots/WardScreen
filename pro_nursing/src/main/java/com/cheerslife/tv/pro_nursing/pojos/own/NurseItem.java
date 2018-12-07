package com.cheerslife.tv.pro_nursing.pojos.own;

import android.graphics.Color;

import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.utils.StringUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.LinkedList;
import java.util.TreeMap;

/**
 * Author:rent
 * date:2018/12/6
 * des:
 */
public class NurseItem {

    public TreeMap<P_NurseItem, LinkedList<NurseItem.NurseItemInterface>> important_data = Maps.newTreeMap();//重要数据

    public LinkedList<NurseItemContent> unimportant_data = Lists.newLinkedList();//非重要数据


    public void sortUnImportantData() {
        LinkedList<LinkedList<NurseItemContent>> multiterm = Lists.newLinkedList();
        Object object = new Object();
        for (NurseItemContent itemContent : unimportant_data) {
            if (itemContent.p_nurseItem.getShowType() == 1) {
                short column = (short) (itemContent.p_nurseItem.getColumnNumber() + 1);
                short offset = (short) (column - multiterm.size());
                if (offset > 0) {
                    for (int i = multiterm.size(); i < column; i++) {

                    }
                }



            } else {

            }
        }
    }


    public static class NurseItemContent implements NurseItemInterface {
        public P_NurseItem p_nurseItem;
        public P_NurseItemSub p_nurseItemSub;
        public LinkedList<P_Patient> p_patients = Lists.newLinkedList();
        public LinkedList<P_NurseItemRecord> p_nurseItemRecords = Lists.newLinkedList();

        @Override
        public String getName() {
            return p_nurseItemSub.getPeriodName();
        }

        @Override
        public short getRowLines() {
            return p_nurseItemSub.getMaxLine();
        }

        @Override
        public int getTitleColor() {
            int color;
            try {
                color = Color.parseColor(p_nurseItemSub.getTitleColor());
            } catch (Exception e) {
                color = Color.parseColor("#ff0086cd");
            }
            return color;
        }

        @Override
        public short getTotalNum() {
            return (short) p_patients.size();
        }

        @Override
        public LinkedList<P_Patient> getPatients() {
            return p_patients;
        }

        @Override
        public int getBedColor() {
            int color;
            try {
                color = Color.parseColor(p_nurseItemSub.getBedNoColor());
            } catch (Exception e) {
                color = Color.parseColor("#ee000000");
            }
            return color;
        }
    }

    public static class NurseTempItemContent implements NurseItemInterface {
        public P_NurseTempItem p_nurseTempItem;
        public LinkedList<P_Patient> p_patients = Lists.newLinkedList();
        public LinkedList<P_NurseTempItemSub> p_nurseTempItemConditions = Lists.newLinkedList();

        @Override
        public String getName() {
            return p_nurseTempItem.getFrequencyName();
        }

        @Override
        public short getRowLines() {
            return p_nurseTempItem.getMaxLine();
        }

        @Override
        public int getTitleColor() {
            int color;
            try {
                color = Color.parseColor(p_nurseTempItem.getTitleColor());
            } catch (Exception e) {
                color = Color.parseColor("#ff0086cd");
            }
            return color;
        }

        @Override
        public short getTotalNum() {
            return (short) p_patients.size();
        }

        @Override
        public LinkedList<P_Patient> getPatients() {
            return p_patients;
        }

        @Override
        public int getBedColor() {
            int color;
            try {
                color = Color.parseColor(p_nurseTempItem.getBedColor());
            } catch (Exception e) {
                color = Color.parseColor("#ee000000");
            }
            return color;
        }
    }

    public interface NurseItemInterface {
        String getName();

        short getRowLines();

        int getTitleColor();

        short getTotalNum();

        LinkedList<P_Patient> getPatients();

        int getBedColor();
    }
}
