package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;
import io.realm.annotations.Required;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-护理项目
 */
@RealmClass
public class P_NurseItem implements RealmModel, Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeID + ItemID).hashCode();
    }

    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String ItemID;//项目编号
    @JsonProperty
    private String ItemName;//项目内容
    @JsonProperty
    private boolean IsImportantShow;//重点显示
    @JsonProperty
    private short TitleColor;//标题颜色
    @JsonProperty
    private String ColumnNames;//列名称
    @JsonProperty
    private String ItemType;//项目类别
    @JsonProperty
    private boolean SuccessionFlag;//交接班

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getItemName() {
        return ItemName;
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
}
