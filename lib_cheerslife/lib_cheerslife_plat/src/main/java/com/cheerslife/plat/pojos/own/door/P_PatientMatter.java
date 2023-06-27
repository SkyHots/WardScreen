package com.cheerslife.plat.pojos.own.door;

import com.cheerslife.utils.StringUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    private String MatterName;
    @JsonProperty
    private String BackgroundColor;
    @JsonProperty
    private String IconPath;
    @JsonProperty
    private int ShowOrder;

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

    public static final String[] ALLERGY_NAMES_TO_FIND = {"青霉素过敏史", "头孢类过敏史", "磺胺类过敏史", "其他类过敏", "林可霉素过敏", "斑蝥注射液过敏", "氨基酸过敏", "榄香烯过敏", "链霉素过敏史",
            "左氧氟沙星过敏史", "刺五加过敏史", "别嘌醇过敏史", "阿奇霉素过敏史", "喹诺酮类过敏史"};
    private static final String SEGREGATION_NAMES_TO_FIND = "床边隔离";
    public static final String[] EAT_NAMES_TO_FIND = {"普食", "饮食自理", "VIP套餐", "糖尿病饮食", "半流", "流质", "禁食", "软食", "清真饮食", "米粥"
            , "肾衰", "糖尿病称重", "低蛋白饮食", "低盐", "低脂", "鼻饲", "自理", "软食低盐", "低嘌呤"};

    public static List<String> findObjects(List<P_PatientMatter> list, String[] constants) {
        List<String> result = new ArrayList<>();
        for (P_PatientMatter obj : list) {
            if (Arrays.asList(constants).contains(obj.getMatterName())) {
                result.add(obj.getMatterName());
            }
        }
        return result;
    }

    public static List<String> findLikeSegregation(List<P_PatientMatter> list) {
        List<String> result = new ArrayList<>();
        for (P_PatientMatter obj : list) {
            if (obj.getMatterName().contains(SEGREGATION_NAMES_TO_FIND)) {
                result.add(obj.getMatterName());
            }
        }
        return result;
    }

    public static List<P_PatientMatter> filterObjects(List<P_PatientMatter> list) {
        List<P_PatientMatter> result = new ArrayList<>();
        for (P_PatientMatter patientMatter : list) {
            if (!Arrays.asList(ALLERGY_NAMES_TO_FIND).contains(patientMatter.getMatterName()) && !Arrays.asList(ALLERGY_NAMES_TO_FIND).contains(patientMatter.getMatterName()) &&
                    !patientMatter.getMatterName().contains(SEGREGATION_NAMES_TO_FIND)) {
                result.add(patientMatter);
            }
        }
        return result;
    }
}
