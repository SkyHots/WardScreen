package com.cheerslife.tv.pro_nursing.pojos;

import com.cheerslife.pojos.AbsKeyPojo;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class NurseItem123 extends AbsKeyPojo<String> implements Serializable {
    @Override
    public String getID() {
        return ItemID;
    }

    @Override
    public String getName() {
        return ItemName;
    }

    @JsonProperty
    private String ItemID;

    @JsonProperty
    public String OfficeID;

    @JsonProperty
    private String ItemName;

    @JsonProperty
    public boolean IsImportantShow;

    @JsonProperty
    public Integer DisplayOrder;

    @JsonProperty
    public String TitleColor;

    @JsonProperty
    public String ColumnNames;

    @JsonProperty
    public String ItemType;

    @JsonProperty
    public boolean SuccessionFlag;

    @JsonProperty
    public String CreateTime;

    @JsonProperty
    public String CreatedBy;

    @JsonProperty
    public String ModifyTime;

    @JsonProperty
    public String ModifiedBy;

    @JsonProperty
    public boolean IsDeleted;


    @JsonProperty
    private List<NurseSubItem> PeriodItems;

    public List<NurseSubItem> getPeriodItems() {
        return PeriodItems != null ? PeriodItems : Lists.newArrayList();
    }


}
