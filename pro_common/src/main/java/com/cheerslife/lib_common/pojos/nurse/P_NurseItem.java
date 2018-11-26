package com.cheerslife.lib_common.pojos.nurse;

import com.cheerslife.lib_common.pojos.ComPojo;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-护理项目
 */
public class P_NurseItem extends ComPojo {
    private String OfficeID;//科室编号
    private String ItemID;//项目编号
    private String ItemName;//项目内容
    private boolean IsImportantShow;//重点显示
    private short TitleColor;//标题颜色
    private String ColumnNames;//列名称
    private String ItemType;//项目类别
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
