package com.cheerslife.plat.pojos.own.nurse;


import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/26
 * des:护士-体温项目设置表
 */
@RealmClass
public class P_NurseTempItem implements RealmModel,Initialization, IJsonPojo, Serializable {
    @PrimaryKey
    private int UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(FrequencyID).hashCode();
        if (ConditionRule != null) {
            for (P_NurseTempItemSub sub : ConditionRule) {
                sub.init(null);
            }
        }
    }

    @JsonProperty
    private String FrequencyID;//体温周期编号
    @JsonProperty
    private String OfficeID;//科室编号
    @JsonProperty
    private String ItemID;//护理项目编号
    @JsonProperty
    private String FrequencyName;//周期名称
    @JsonProperty
    private short DisplayOrder;//显示顺序
    @JsonProperty
    private short Priority;//优先级
    @JsonProperty
    private short MaxLine;//最大行数
    @JsonProperty
    private String Description;//描述
    @JsonProperty
    private String TitleSize;//字体大小
    @JsonProperty
    private String TitleColor;//字体颜色
    @JsonProperty
    private String BedSize;//床号字体大小
    @JsonProperty
    private String BedColor;//床号字体颜色
    @JsonProperty
    private String DisplayContent;//显示内容
    @JsonProperty
    private Date ExecTime;//执行时间

    @JsonProperty
    @Ignore
    private List<P_NurseTempItemSub> ConditionRule;

    public List<P_NurseTempItemSub> getConditionRule() {
        return ConditionRule;
    }

    private RealmList<P_NurseTempItemSub> nurseTempItemSubs;

    public RealmList<P_NurseTempItemSub> getNurseTempItemSubs() {
        return nurseTempItemSubs;
    }


    public String getFrequencyID() {
        return FrequencyID;
    }

    public String getOfficeID() {
        return OfficeID;
    }

    public String getItemID() {
        return ItemID;
    }

    public String getFrequencyName() {
        return FrequencyName != null ? FrequencyName : " ";
    }

    public short getDisplayOrder() {
        return DisplayOrder;
    }

    public short getPriority() {
        return Priority;
    }

    public short getMaxLine() {
        return MaxLine;
    }

    public String getDescription() {
        return Description;
    }

    public String getTitleSize() {
        return TitleSize;
    }

    public String getTitleColor() {
        return TitleColor;
    }

    public String getBedSize() {
        return BedSize;
    }

    public String getBedColor() {
        return BedColor;
    }

    public String getDisplayContent() {
        return DisplayContent;
    }

    public Date getExecTime() {
        return ExecTime;
    }
}
