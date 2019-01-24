package com.cheerslife.tv.pro_nursing.pojos.own;

import android.graphics.Color;

import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Author:rent
 * date:2018/12/6
 * des:
 */
public class NurseItem {

    public TreeMap<P_NurseItem, TreeSet<NurseItemInterface>> important_data = Maps.newTreeMap();//重要数据

    public LinkedList<NurseItemContent> unimportant_data = Lists.newLinkedList();//非重要数据


    public static LinkedList<UmImportantContent> sortUnImportantData(LinkedList<NurseItemContent> data) {
        LinkedList<UmImportantContent> multiterm = Lists.newLinkedList();
        LinkedList<UmImportantContent> oneiterm = Lists.newLinkedList();
        for (NurseItemContent itemContent : data) {
            if (itemContent.p_nurseItem.getShowType() == 1) {
                short column = (short) (itemContent.p_nurseItem.getColumnNumber() + 1);
                short offset = (short) (column - multiterm.size());
                if (offset > 0) {
                    for (int i = multiterm.size(); i < column; i++) {
                        multiterm.add(i, new UmImportantContent(true));
                    }
                }
                short columnNumber = itemContent.p_nurseItem.getColumnNumber();
                short spanCount = itemContent.p_nurseItem.getCombineColumnCount();
                UmImportantContent content = multiterm.get(columnNumber);
                if (spanCount > content.maxColmSpan)
                    content.maxColmSpan = spanCount;
                short row = (short) (itemContent.p_nurseItem.getRowNumber() + 1);
                offset = 0;
                offset = (short) (row - content.unimportant_data.size());
                if (offset > 0) {
                    for (int i = content.unimportant_data.size(); i < row; i++) {
                        content.unimportant_data.add(i, new NurseItemContent());
                    }
                }
                NurseItemContent itemContent1 = content.unimportant_data.get(itemContent.p_nurseItem.getRowNumber());
                itemContent1.p_nurseItemSub = itemContent.p_nurseItemSub;
                itemContent1.p_nurseItem = itemContent.p_nurseItem;
                itemContent1.p_patients = itemContent.p_patients;
                itemContent1.p_nurseItemRecords = itemContent.p_nurseItemRecords;

            } else {
                UmImportantContent umImportantContent = new UmImportantContent(false);
                umImportantContent.maxColmSpan = 1;
                umImportantContent.unimportant_data.add(itemContent);
                oneiterm.add(umImportantContent);
            }
        }
        multiterm.addAll(oneiterm);
        return multiterm;
    }

    public static class UmImportantContent {
        public boolean isMultiple;
        public short maxColmSpan;
        public LinkedList<NurseItemContent> unimportant_data = Lists.newLinkedList();

        public UmImportantContent(boolean isMultiple) {
            this.isMultiple = isMultiple;
        }
    }

    public static class NurseItemContent implements NurseItemInterface {
        public P_NurseItem p_nurseItem;
        public P_NurseItemSub p_nurseItemSub;
        public LinkedList<P_Patient> p_patients = Lists.newLinkedList();
        public LinkedList<P_NurseItemRecord> p_nurseItemRecords = Lists.newLinkedList();

        @Override
        public String getName() {
            if (p_nurseItemSub != null)
                return p_nurseItemSub.getPeriodName();
            else
                return " ";
        }

        @Override
        public short getRowLines() {
            if (p_nurseItemSub != null)
                return p_nurseItemSub.getMaxLine() > 0 ? p_nurseItemSub.getMaxLine() : 1;
            else
                return 1;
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

        @Override
        public String getSubId() {
            return p_nurseItemSub.getPeriodID();
        }

        @Override
        public String getItemId() {
            return p_nurseItemSub.getItemID();
        }

        @Override
        public int getOrder() {
            return p_nurseItemSub.getOrder();
        }
    }

    public static class NurseTempItemContent implements NurseItemInterface {
        public P_NurseTempItem p_nurseTempItem;
        public LinkedList<P_Patient> p_patients = Lists.newLinkedList();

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

        @Override
        public String getSubId() {
            return p_nurseTempItem.getFrequencyID();
        }

        @Override
        public String getItemId() {
            return p_nurseTempItem.getItemID();
        }

        @Override
        public int getOrder() {
            return p_nurseTempItem.getDisplayOrder();
        }
    }

    public interface NurseItemInterface {
        String getName();

        short getRowLines();

        int getTitleColor();

        short getTotalNum();

        LinkedList<P_Patient> getPatients();

        int getBedColor();

        String getSubId();

        String getItemId();

        int getOrder();
    }
}
