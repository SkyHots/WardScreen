package com.cheerslife.tv.pro_nursing.pojos.own;

import com.cheerslife.pojos.AbsKeyPojo;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class ChangeBed extends AbsKeyPojo<String> implements Serializable {

    private String oldBed;
    private String newBed;

    public ChangeBed(String oldBed, String newBed) {
        this.oldBed = oldBed;
        this.newBed = newBed;
    }

    @Override
    public String getID() {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }

    public String getOldBed() {
        return oldBed;
    }

    public String getNewBed() {
        return newBed;
    }


    static public List<ChangeBed> test() {
        List<ChangeBed> list = Lists.newArrayList();
        list.add(new ChangeBed("+10床", "20床"));
        list.add(new ChangeBed("5床", "10床"));
        list.add(new ChangeBed("11床", "12床"));
        list.add(new ChangeBed("+01床", "05床"));
        list.add(new ChangeBed("10床", "50床"));
        list.add(new ChangeBed("12床", "20床"));
        list.add(new ChangeBed("10床", "+20床"));
        list.add(new ChangeBed("+10床", "50床"));
        list.add(new ChangeBed("11床", "12床"));
        list.add(new ChangeBed("+01床", "05床"));
        list.add(new ChangeBed("5床", "10床"));
        list.add(new ChangeBed("12床", "+20床"));
        return list;
    }
}
