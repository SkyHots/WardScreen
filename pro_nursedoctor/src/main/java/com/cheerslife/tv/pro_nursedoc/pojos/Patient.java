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

    public Patient(int bed, String patientName, String sex, String age, String doctor) {
        this.bed = bed;
        this.patientName = patientName;
        this.sex = sex;
        this.age = age;
        this.doctor = doctor;
        items = Lists.newArrayList();
        Random random = new Random();
        switch (random.nextInt(5)) {
            case 1:
                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                break;
            case 2:
                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"葡萄糖注射液 0"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));

                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"葡萄糖注射液 0"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                break;
            case 3:
                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"葡萄糖注射液 0"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                break;
            case 4:
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));

                items.add(new Item(0, "血压(Q4H)", new String[]{"8:00", "13:00", "19:00"}));
                items.add(new Item(1, "静脉输液(BID)", new String[]{"葡萄糖注射液 0"}));
                items.add(new Item(1, "静脉输液(QD)", new String[]{"葡萄糖注射液 0", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0", "葡萄糖注射液 0", "静脉输液第二组起 1", "注射用奥美拉唑(奥西康) 0"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));
                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                break;
            case 0:
                items.add(new Item(1, "静脉输液(QD)", new String[]{"奥美注射液"}));
                items.add(new Item(2, "饮食", new String[]{"半流食", "", ""}));

                items.add(new Item(2, "费用类型", new String[]{"市医保", "", ""}));
                break;
        }
    }
}
