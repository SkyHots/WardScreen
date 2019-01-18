package com.cheerslife.plat.pojos.own;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import io.realm.RealmModel;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2018/11/29
 * des:
 */
@RealmClass
public class P_ColorConfig implements RealmModel, Initialization, IJsonPojo, Serializable {
    public String getUUID() {
        return UUID;
    }

    @PrimaryKey
    private String UUID;
    boolean isNew = true;
    long time = TimeUtils.getNowTime();
    @Override
    public void init(Context cx, Object... params) {
        UUID = (String) params[0];
        if ("nurseLevel_1".equalsIgnoreCase(UUID)) {
            Level = "Ⅰ级护理";
        } else if ("nurseLevel_2".equalsIgnoreCase(UUID)) {
            Level = "Ⅱ级护理";
        } else if ("nurseLevel_3".equalsIgnoreCase(UUID)) {
            Level = "Ⅲ级护理";
        } else if ("nurseLevel_4".equalsIgnoreCase(UUID)) {
            Level = "特级护理";
        } else if ("nurseLevel_0".equalsIgnoreCase(UUID)) {
            Level = "空护理级别";
        } else if ("condition_heavy".equalsIgnoreCase(UUID)) {
            Level = "病重";
        } else if ("condition_dangerous".equalsIgnoreCase(UUID)) {
            Level = "病危";
        } else if ("patient_name".equalsIgnoreCase(UUID)) {
            Level = "病人姓名";
        } else if ("sex_man".equalsIgnoreCase(UUID)) {
            Level = "男";
        } else if ("sex_women".equalsIgnoreCase(UUID)) {
            Level = "女";
        }
        if (IsDeleted)
            isNew = false;
    }

    private String Level;

    @JsonProperty
    private String FirstColor;
    @JsonProperty
    private String SecondColor;

    public String getLevel() {
        return Level;
    }

    public String getFirstColor() {
        return FirstColor;
    }

    public String getSecondColor() {
        return SecondColor;
    }
    @JsonProperty
    private boolean IsDeleted;
}
