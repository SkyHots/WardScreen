package com.cheerslife.tv.pro_nursing.pojos.own;

import com.cheerslife.pojos.AbsKeyPojo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class DutyDoctor extends AbsKeyPojo<String> implements Serializable {

    private String docID;
    private String docName;
    private String phone;
    private String imgUrl;

    public DutyDoctor(String docID, String docName, String phone, String imgUrl) {
        this.docID = docID;
        this.docName = docName;
        this.phone = phone;
        this.imgUrl = imgUrl;
    }

    @Override
    public String getID() {
        return docID;
    }

    @Override
    public String getName() {
        return docName;
    }

    public String getPhone() {
        return phone;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    static public List<DutyDoctor> test() {
        List<DutyDoctor> list = Lists.newArrayList();
        list.add(new DutyDoctor("1", "赵玉佩", "13811111111", ""));

        list.add(new DutyDoctor("2", "周雪峰", "13811111111", ""));
        list.add(new DutyDoctor("3", "彭凌亚", "13811111111", ""));
        list.add(new DutyDoctor("4", "李克强", "13811111111", ""));
        list.add(new DutyDoctor("4", "温家宝", "13811111111", ""));
        return list;
    }


}
