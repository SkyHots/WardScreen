package com.cheerslife.plat.pojos.own.door;

import com.cheerslife.utils.StringUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

/**
 * Author:rent
 * date:2019/7/11
 * des:
 */
public class P_PatientMatter implements Serializable {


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
    private String MatterName = "";
    @JsonProperty
    private String BackgroundColor;
    @JsonProperty
    private String IconPath;
    @JsonProperty
    private int ShowOrder;
    @JsonProperty
    private String OrderContent = "";
    @JsonProperty
    private boolean isSecondMenu = false;

    public boolean isSecondMenu() {
        return isSecondMenu;
    }

    public void setMatterName(String matterName) {
        MatterName = matterName;
    }

    public void setSecondMenu(boolean secondMenu) {
        isSecondMenu = secondMenu;
    }

    public void setBackgroundColor(String backgroundColor) {
        BackgroundColor = backgroundColor;
    }

    public void setIconPath(String iconPath) {
        IconPath = iconPath;
    }

    public String getOrderContent() {
        return OrderContent;
    }

    public String getBedNO() {
        return BedNO;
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
