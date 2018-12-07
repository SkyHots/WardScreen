package com.cheerslife.tv.pro_education.pojos.own;

import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.AbsKeyPojo;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/13
 * des:
 */
public class EduFileItem extends AbsKeyPojo<String> implements Serializable {
    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getName() {
        return fileTitle;
    }

    private String id;
    private String fileTitle;
    private int fileType; //0 doc 1 ppt 2 pdf 3 video
    private String fileURl;
    private String fileImgUrl;
    private String EduClass;
    private String EduSubClass;
    private String doctorHeadUrl;
    private String doctorName;
    private int BrowseTimes;
    private int PraiseTimes;

    public EduFileItem(String id, String fileTitle, int fileType, String eduClass, String eduSubClass, String doctorHeadUrl, String doctorName, int browseTimes, int praiseTimes) {
        this(id,"", fileTitle, fileType, eduClass, eduSubClass, doctorHeadUrl, doctorName, browseTimes, praiseTimes);
    }

    public EduFileItem(String id, String fileImgUrl, String fileTitle, int fileType, String eduClass, String eduSubClass, String doctorHeadUrl, String doctorName, int browseTimes, int praiseTimes) {
        this.id = id;
        this.fileImgUrl = fileImgUrl;
        this.fileTitle = fileTitle;
        this.fileType = fileType;
        EduClass = eduClass;
        EduSubClass = eduSubClass;
        this.doctorHeadUrl = doctorHeadUrl;
        this.doctorName = doctorName;
        BrowseTimes = browseTimes;
        PraiseTimes = praiseTimes;
    }

    public String getFileImgUrl() {
        return fileImgUrl != null ? (String.format("http://%s:%s/api/resourceCenter", Plat.DEFAULT_HOST, Plat.DEFAULT_PORT)
                + fileImgUrl) : " ";
    }

    public int getFileType() {
        return fileType;
    }

    public String getEduClass() {
        return EduClass;
    }

    public String getEduSubClass() {
        return EduSubClass;
    }

    public String getDoctorHeadUrl() {
        return doctorHeadUrl;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public int getBrowseTimes() {
        return BrowseTimes;
    }

    public int getPraiseTimes() {
        return PraiseTimes;
    }


    static public List<EduFileItem> test() {
        List<EduFileItem> list = Lists.newArrayList();
        list.add(new EduFileItem("1", "全身麻醉期间严重并发问题处理学科技术", 0, "医学知识", "内科",
                "", "护士长", 56, 10));
        list.add(new EduFileItem("2", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 56, 10));

        list.add(new EduFileItem("3", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 56, 10));

        list.add(new EduFileItem("4", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("5", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("6", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("7", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("8", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("9", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("10", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("11", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("12", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("13", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("14", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("15", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("16", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("17", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        list.add(new EduFileItem("18", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));
        return list;
    }


    static public List<EduFileItem> test1() {
        List<EduFileItem> list = Lists.newArrayList();
        list.add(new EduFileItem("1", "全身麻醉期间严重并发问题处理学科技术", 0, "医学知识", "内科",
                "", "护士长", 56, 10));
        list.add(new EduFileItem("2", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 56, 10));

        list.add(new EduFileItem("3", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 56, 10));

        list.add(new EduFileItem("4", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("5", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("6", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("7", "全身麻醉期间严重并发问题处理学科技术全身麻醉期间严重并发问题处理学科技术", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("8", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("9", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("10", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("11", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        list.add(new EduFileItem("12", "内科学笔记整理", 2, "医学知识", "内科",
                "", "护士长", 64, 30));

        return list;
    }
}
