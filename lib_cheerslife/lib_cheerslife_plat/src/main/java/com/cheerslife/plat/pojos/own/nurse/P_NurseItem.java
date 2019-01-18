package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;
import io.realm.annotations.Required;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-护理项目
 */
@RealmClass
public class P_NurseItem implements RealmModel, Initialization, IJsonPojo, Serializable, Comparable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + ItemID).hashCode();
        if (PeriodItems != null) {
            for (P_NurseItemSub sub : PeriodItems) {
                sub.init(null);
            }
        }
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
    private String ItemName;//项目内容
    @JsonProperty
    private boolean IsImportantShow;//重点显示
    @JsonProperty
    private short DisplayOrder;//显示顺序
    @JsonProperty
    private short TitleColor;//标题颜色
    @JsonProperty
    private String ColumnNames;//列名称
    @JsonProperty
    private String ItemType;//项目类别
    @JsonProperty
    private boolean SuccessionFlag;//交接班
    @JsonProperty
    private short ShowType;//显示类型 单项还是多项
    @JsonProperty
    private short ColumnNumber;//列号  0开始
    @JsonProperty
    private short RowNumber;//行号 0开始
    @JsonProperty
    private short CombineSpanCount;//跨行
    @JsonProperty
    private short CombineColumnCount;//跨列


    @JsonProperty
    @Ignore
    private List<P_NurseItemSub> PeriodItems;//护理子项目

    public List<P_NurseItemSub> getItemSubs() {
        return PeriodItems;
    }

    private RealmList<P_NurseItemSub> itemSubs;//

    public RealmList<P_NurseItemSub> getPeriodItems() {
        return itemSubs;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getItemName() {
        return ItemName != null ? ItemName : " ";
    }

    public boolean isImportantShow() {
        return IsImportantShow;
    }

    public short getTitleColor() {
        return TitleColor;
    }

    public String getColumnNames() {
        return ColumnNames;
    }

    public String getItemType() {
        return ItemType;
    }

    public boolean isSuccessionFlag() {
        return SuccessionFlag;
    }

    public short getDisplayOrder() {
        return DisplayOrder;
    }


    public short getShowType() {
        return ShowType;
    }

    public short getColumnNumber() {
        return ColumnNumber;
    }

    public short getRowNumber() {
        return RowNumber;
    }

    public short getCombineColumnCount() {
        return CombineColumnCount;
    }

    @Override
    public int compareTo(Object o) {
        if (o instanceof P_NurseItem) {
            P_NurseItem nurseItem = (P_NurseItem) o;
            if (DisplayOrder > nurseItem.DisplayOrder)
                return 1;
            else
                return -1;
        }
        return 0;
    }
}
