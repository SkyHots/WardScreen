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
 * des:护士-体温项目设置表
 */
@RealmClass
public class P_NurseTemp implements RealmModel,Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(ConditionID).hashCode();
    }

    private String ConditionID;//体温周期编号
    private String OfficeID;//科室编号
    private String ItemID;//护理项目编号
    private String PeriodName;//周期名称
    private short Priority;//优先级
    private short MaxLine;//最大行数
    private String Description;//描述
    private String FontSize;//字体设置
    private short DisplayStyle;//显示风格

    public String getConditionID() {
        return ConditionID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getPeriodName() {
        return PeriodName;
    }

    public short getPriority() {
        return Priority;
    }

    public short getMaxLine() {
        return MaxLine;
    }

    public String getDescription() {
        return Description;
    }

    public String getFontSize() {
        return FontSize;
    }

    public short getDisplayStyle() {
        return DisplayStyle;
    }
}
