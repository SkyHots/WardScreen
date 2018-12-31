package com.cheerslife.plat.pojos.own.nurse;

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
 * des:护士-执行频率表
 */
@RealmClass
public class P_NurseItemGatherFreq implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(PeriodID).hashCode();
    }

    private String PeriodID;//执行频率编号
    private String PeriodName;//执行频率名称
    private String HISID;//HIS编号
    private String HISName;//HIS名称
    private short PerfromTimes;//医嘱执行次数
    private boolean IsDoctorsHints;//测量标记提示

    public String getPeriodID() {
        return PeriodID;
    }

    public String getPeriodName() {
        return PeriodName;
    }

    public String getHISID() {
        return HISID;
    }

    public String getHISName() {
        return HISName;
    }

    public short getPerfromTimes() {
        return PerfromTimes;
    }

    public boolean isDoctorsHints() {
        return IsDoctorsHints;
    }
}
