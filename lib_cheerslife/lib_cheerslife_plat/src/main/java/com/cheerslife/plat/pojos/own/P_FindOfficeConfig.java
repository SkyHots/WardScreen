package com.cheerslife.plat.pojos.own;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.interfaces.IRealmData;
import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.ArrayUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.realm.RealmList;
import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/3/11
 * des:
 */
@RealmClass
public class P_FindOfficeConfig implements IRealmData, Serializable {
    @PrimaryKey
    private int UUID;
    private String OFFWARD;

    @Override
    public void init(Context cx, Object... params) {
        UUID = String.valueOf(OfficeConfigID).hashCode();
        if (!IsDeleted)
            OFFWARD = Plat.OFFICEID + Plat.WARDID;
    }

    @JsonProperty
    private String OfficeConfigID;
    @JsonProperty
    private String OfficeConfigName;
    @JsonProperty
    private String ServiceObject;
    @JsonProperty
    private int AssignValueType;
    @JsonProperty
    private String SelectValueLibrary;
    @JsonProperty
    private String Remark;
    @JsonProperty
    private String CreateTime;
    @JsonProperty
    private boolean IsDeleted;
    @JsonProperty
    private String CreatedBy;
    @JsonProperty
    private String ModifyTime;
    @JsonProperty
    private String ModifiedBy;
    @JsonProperty
    private String OfficeConfigValue;
    @JsonProperty
    private String OfficeConfigType;

    public String getOfficeConfigID() {
        return OfficeConfigID;
    }

    public String getOfficeConfigName() {
        return OfficeConfigName;
    }

    public String getServiceObject() {
        return ServiceObject;
    }

    public int getAssignValueType() {
        return AssignValueType;
    }

    public String getSelectValueLibrary() {
        return SelectValueLibrary;
    }

    public String getRemark() {
        return Remark;
    }

    public String getCreateTime() {
        return CreateTime;
    }

    public boolean isDeleted() {
        return IsDeleted;
    }

    public String getCreatedBy() {
        return CreatedBy;
    }

    public String getModifyTime() {
        return ModifyTime;
    }

    public String getModifiedBy() {
        return ModifiedBy;
    }

    public String getOfficeConfigValue() {
        return OfficeConfigValue;
    }

    public String getOfficeConfigType() {
        return OfficeConfigType;
    }

    public static class OFFICECONFIG {
        public static String FIRSTPAGEPOPUE = "诊断首页过滤";
        public static String PATIENTLISTPAGE = "诊断关键字过滤";
        public static String PATIENTDETAIPAGE = "诊断医嘱过滤";
        public static String NAMEDISPLAYED = "大屏病患中心姓名过滤";
    }

    public static String FindOfficeConfigString(String configname, String diagnose) {
        try {
            if (StringUtils.isBlank(diagnose))
                return "";
            P_FindOfficeConfig officeConfig = Plat.getRealm().where(P_FindOfficeConfig.class).equalTo("OfficeConfigName", configname).findFirst();
            if (officeConfig != null && officeConfig.OfficeConfigValue != null) {
                if (officeConfig.OfficeConfigValue.contains("EMPTY")) {
                    return "";
                }
                if (officeConfig.OfficeConfigType != null) {
                    if ("部分替换".equals(officeConfig.OfficeConfigType)) {
                        String[] ss = officeConfig.getOfficeConfigValue().split("\\|");
                        for (String str : ss) {
                            Pattern p = Pattern.compile(str);
                            Matcher m = p.matcher(diagnose);
                            StringBuilder stringBuilder = new StringBuilder();
                            for (int i = str.length(); i > 0; i--) {
                                stringBuilder.append("*");
                            }
                            diagnose = m.replaceAll(stringBuilder.toString());
                        }
                        return diagnose;
                    } else if ("全部替换".equals(officeConfig.OfficeConfigType)) {
                        StringBuilder stringBuilder = new StringBuilder();
                        for (int i = diagnose.length(); i > 0; i--) {
                            stringBuilder.append("*");
                        }
                        return stringBuilder.toString();
                    }
                }
            } else if (officeConfig != null && "全部替换".equals(officeConfig.OfficeConfigType)) {
                StringBuilder stringBuilder = new StringBuilder();
                for (int i = diagnose.length(); i > 0; i--) {
                    stringBuilder.append("*");
                }
                return stringBuilder.toString();
            }
            return diagnose;
        } catch (Exception e) {
            return diagnose;
        }

    }

    public static String FindNameConfigString(String configname, String name) {
        try {
            P_FindOfficeConfig officeConfig = Plat.getRealm().where(P_FindOfficeConfig.class).equalTo("OfficeConfigName", configname).findFirst();
            if ("1个*".equals(officeConfig.OfficeConfigValue)) {
                char[] names = name.toCharArray();
                if (names.length > 1)
                    names[1] = '*';
                return String.valueOf(names);
            } else if ("2个*".equals(officeConfig.OfficeConfigValue)) {
                char[] names = name.toCharArray();
                if (names.length > 2) {
                    names[1] = '*';
                    names[2] = '*';
                } else if (names.length > 1) {
                    names[1] = '*';
                }
                return Arrays.toString(names);
            }
            return name;
        } catch (Exception e) {
            return name;
        }
    }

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
}
