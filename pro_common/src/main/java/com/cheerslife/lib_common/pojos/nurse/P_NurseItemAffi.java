package com.cheerslife.lib_common.pojos.nurse;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士—-体征记录表
 */
public class P_NurseItemAffi extends ComPojo {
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
