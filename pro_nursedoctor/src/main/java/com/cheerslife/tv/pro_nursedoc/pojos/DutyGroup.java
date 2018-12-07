package com.cheerslife.tv.pro_nursedoc.pojos;

import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.pojos.AbsKeyPojo;

import java.io.Serializable;
import java.util.List;

public class DutyGroup extends AbsKeyPojo<String> implements Serializable {
    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getName() {
        return title;
    }

    private String id;
    private String title;
    private List<NuDoctor> nuDoctors;
    private String[] beds;

    private int total;
    private int todayout;
    private int todayin;
    private int todayopt;
    public String date;


    public DutyGroup(String id, String title, List<NuDoctor> nuDoctors, String[] beds) {
        this.id = id;
        this.title = title;
        this.nuDoctors = nuDoctors;
        this.beds = beds;

        this.total = 12;
        this.todayin = 2;
        this.todayout = 1;
        this.todayopt = 1;
    }


    public int getTotal() {
        return total;
    }

    public int getTodayout() {
        return todayout;
    }

    public int getTodayin() {
        return todayin;
    }

    public int getTodayopt() {
        return todayopt;
    }

    public String getDate() {
        return date;
    }

    public List<NuDoctor> getNuDoctors() {
        return nuDoctors;
    }

    public String[] getBeds() {
        return beds;
    }


}
