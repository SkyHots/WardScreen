package com.cheerslife.tv.pro_nursedoc.pojos;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import io.realm.Realm;

/**
 * Author:rent
 * date:2018/12/3
 * des:
 */
public class Group {
    public P_UserGroup userGroup;
    public TreeSet<P_Nurse> nurses;
    public LinkedHashMap<String, P_Patient> beds;

    public Set<P_Nurse> getNurses() {
        return nurses != null ? nurses : Sets.newHashSet();
    }


    public String[] getBeds() {
        if (beds == null)
            return null;
        String[] strings = new String[beds.keySet().size()];
        int i = 0;
        for (String bed : beds.keySet()) {
            strings[i] = bed;
            i++;
        }
        return strings;
    }

    public String getLevelColor(String bed) {
        if (beds == null || !beds.containsKey(bed) || beds.get(bed) == null)
            return "#ffcccccc";
        P_Patient patient = beds.get(bed);
        if (patient != null){
            P_ColorConfig colorConfig = Plat.getRealm().where(P_ColorConfig.class).equalTo("Level", patient.getNurseLevel())
                    .equalTo("isNew", true).findFirst();
            return colorConfig == null ? null : colorConfig.getFirstColor();
        }
        return "#ffcccccc";
    }
}


