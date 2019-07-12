package com.cheerslife.plat.pojos.own.door;

import android.content.Context;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.utils.StringUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/7/11
 * des:
 */
@RealmClass
public class P_PatientMatter implements IRealmData, Serializable, Cloneable {

    @PrimaryKey
    private int UUID;
    private String OFFWARD;
    private String BedNO;
    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String MatterID;
    @JsonProperty
    private String MatterConfigID;
    @JsonProperty
    private String MatterName;
    @JsonProperty
    private String BackgroundColor;
    @JsonProperty
    private String IconPath;
    @JsonProperty
    private int ShowOrder;
    private long time=System.currentTimeMillis();
    @Override
    public int getUUID() {
        return UUID;
    }

    @Override
    public RealmList getRealmList() {
        return null;
    }

    @Override
    public List getSubItems() {
        return null;
    }

    @Override
    public void init(Context cx, Object... params) {
        UUID = MatterID.hashCode();
        BedNO = Plat.BEDNO;
        if (!IsDeleted)
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
    }

    public String getOFFWARD() {
        return OFFWARD;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }

    public String getMatterID() {
        return MatterID;
    }

    public String getMatterConfigID() {
        return MatterConfigID;
    }

    public String getMatterName() {
        return MatterName;
    }

    public String getBackgroundColor() {
        return BackgroundColor;
    }

    public String getIconPath() {
        if (StringUtils.isNullOrEmpty(IconPath))
            return "";
        String icon = IconPath.replace("&#xe9", "");
        if (icon.contains(";"))
            icon = icon.replace(";", "");
        return icon;
    }

    public int getShowOrder() {
        return ShowOrder;
    }
}
