package com.cheerslife.plat.pojos.own.patient;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des: 病人注意事项
 */@RealmClass
public class P_PatientNotice implements RealmModel,Initialization, IJsonPojo, Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(MatterID).hashCode();
    }
    private String MatterID;//记录ID
    private String OfficeID;//科室编号
    private String InHosID;//住院号
    private short InHosTimes;//住院次数
    private String MatterConfigID;//注意事项配置ID
    private boolean IsChange;//是否人工修改

}
