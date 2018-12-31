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
 * des:护士-护理项目周期条件采集表
 */
@RealmClass
public class P_NurseItemGather implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + ItemID + PeriodID).hashCode();
    }

    private String OfficeID;//科室编号
    private String ItemID;//项目编号
    private String PeriodID;//频率编号
    private String PeriodName;//周期名称
    private String PeriodType;//周期类别
    private String ShowContent;//显示内容
    private short Order;//序号
    private String ItemSQL;//采集SQL语句
    private short MaxLine;//最大行数
    private String TitleSize;//字体大小
    private String BedNoSize;//床号大小
    private String TitleColor;//标题颜色
    private String BedNoColor;//床号颜色
    private short IsShowLevelHospital;//是否显示出院患者
    private short IsOrderbyStartTime;//按医嘱时间排序标识
    private short IsOrderbySign;//按有标记的排序标识


    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getPeriodID() {
        return PeriodID;
    }

    public String getPeriodName() {
        return PeriodName;
    }

    public String getPeriodType() {
        return PeriodType;
    }

    public String getShowContent() {
        return ShowContent;
    }

    public short getOrder() {
        return Order;
    }

    public String getItemSQL() {
        return ItemSQL;
    }

    public short getMaxLine() {
        return MaxLine;
    }

    public String getTitleSize() {
        return TitleSize;
    }

    public String getBedNoSize() {
        return BedNoSize;
    }

    public String getTitleColor() {
        return TitleColor;
    }

    public String getBedNoColor() {
        return BedNoColor;
    }

    public short getIsShowLevelHospital() {
        return IsShowLevelHospital;
    }

    public short getIsOrderbyStartTime() {
        return IsOrderbyStartTime;
    }

    public short getIsOrderbySign() {
        return IsOrderbySign;
    }
}
