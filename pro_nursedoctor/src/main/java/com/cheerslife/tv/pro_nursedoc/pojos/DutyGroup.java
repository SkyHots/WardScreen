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

    public DutyGroup(String id, String title, List<NuDoctor> nuDoctors, String[] beds) {
        this.id = id;
        this.title = title;
        this.nuDoctors = nuDoctors;
        this.beds = beds;
    }


    public List<NuDoctor> getNuDoctors() {
        return nuDoctors;
    }

    public String[] getBeds() {
        return beds;
    }


}
