package com.cheerslife.tv.pro_nursing.pojos;

import com.cheerslife.pojos.AbsKeyPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class NurseItem extends AbsKeyPojo<String> implements Serializable {
    @Override
    public String getID() {
        return ItemID;
    }

    @Override
    public String getName() {
        return ItemName;
    }

    @JsonProperty
    public String ItemID;

    @JsonProperty
    public String OfficeID;

    @JsonProperty
    public String ItemName;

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
    public List<NurseSubItem> PeriodItems;



}
