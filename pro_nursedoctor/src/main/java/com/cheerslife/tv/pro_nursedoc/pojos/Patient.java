package com.cheerslife.tv.pro_nursedoc.pojos;

import com.google.common.collect.Lists;

import java.util.List;
import java.util.Random;

/**
 * Author:rent
 * date:2018/11/22
 * des:
 */
public class Patient {

    public int bed;
    public String patientName;
    public String sex;
    public String age;
    public String doctor;
    public List<Item> items;

    public class Item {
        public int category;
        public String itemname;
        public  String[] contents;

        public Item(int category, String itemname, String[] contents) {
            this.category = category;
            this.itemname = itemname;
            this.contents = contents;
        }
    }

}
