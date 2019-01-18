package com.cheerslife.plat.pojos.own.nurse;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.RealmResults;
import io.realm.annotations.LinkingObjects;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/12/5
 * des:
 */
@RealmClass
public class P_NurseItemSub implements RealmModel, Initialization, IJsonPojo, Serializable {

    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + ItemID + PeriodID).hashCode();
        if (IsDeleted)
            isNew = false;
    }
    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String ItemID;//项目编号
    @JsonProperty
    private String PeriodID;//频率编号
    @JsonProperty
    private String PeriodName;//周期名称
    @JsonProperty
    private String PeriodType;//周期类别
    @JsonProperty
    private String ShowContent;//显示内容
    @JsonProperty
    private short Order;//序号
    @JsonProperty
    private short MaxLine;//最大行数
    @JsonProperty
    private String TitleSize;//字体大小
    @JsonProperty
    private String BedNoSize;//床号大小
    @JsonProperty
    private String TitleColor;//标题颜色
    @JsonProperty
    private String BedNoColor;//床号颜色
    @JsonProperty
    private boolean IsShowLevelHospital;//是否显示出院患者
    @JsonProperty
    private boolean IsOrderbyStartTime;//按医嘱时间排序标识
    @JsonProperty
    private boolean IsOrderbySign;//按有标记的排序标识

    @LinkingObjects("itemSubs")
    private final RealmResults<P_NurseItem> owners = null;

    public RealmResults<P_NurseItem> getOwners() {
        return owners;
    }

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
        return PeriodName != null ? PeriodName : " ";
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

    public boolean isShowLevelHospital() {
        return IsShowLevelHospital;
    }

    public boolean isOrderbyStartTime() {
        return IsOrderbyStartTime;
    }

    public boolean isOrderbySign() {
        return IsOrderbySign;
    }
}
