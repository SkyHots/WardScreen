package com.cheerslife.pro_basemodel.viewmodel.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;

/**
 * Author:rent
 * date:2019/1/3
 * des:
 */
public class BedPatient implements Initialization {
    public P_Bed bed;
    public String color;
    public boolean isEmpty;


    @Override
    public void init(Context cx, Object... params) {
        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("isNew", true)
                .equalTo("BedNO", bed.getBedNo()).equalTo("OfficeID", Plat.OFFICEID)
                .findFirst();
        if (patient != null)
            color = patient.getLevelColor();
        else
            isEmpty = true;
    }
}
