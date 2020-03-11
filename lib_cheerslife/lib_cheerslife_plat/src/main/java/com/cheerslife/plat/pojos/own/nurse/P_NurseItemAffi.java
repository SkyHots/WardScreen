package com.cheerslife.plat.pojos.own.nurse;


import com.cheerslife.utils.api.TimeUtils;

import java.io.Serializable;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士—-护理项目附属表
 */

public class P_NurseItemAffi implements  Serializable {
    boolean isNew = true;
    long time = TimeUtils.getNowTime();

    private int UUID;

    private String OfficeID;//科室编号
    private String ItemID;//项目编号
    private String ItemIcon;//项目图标
    private String FontColor;//字体颜色
    private String BedNoColor;//床号显示颜色
    private String BackgroundColor;//背景色
    private String Keywords;//关键词

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getItemIcon() {
        return ItemIcon;
    }

    public String getFontColor() {
        return FontColor;
    }

    public String getBedNoColor() {
        return BedNoColor;
    }

    public String getBackgroundColor() {
        return BackgroundColor;
    }

    public String getKeywords() {
        return Keywords;
    }
}
