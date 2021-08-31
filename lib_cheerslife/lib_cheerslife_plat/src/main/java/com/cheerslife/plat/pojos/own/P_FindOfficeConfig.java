package com.cheerslife.plat.pojos.own;

import com.cheerslife.plat.MMKVUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/**
 * Author:rent
 * date:2019/3/11
 * des:
 */
public class P_FindOfficeConfig implements Serializable {


    /**
     * CONFIG_ID : 0000000001
     * CONFIG_NAME : 诊断关键字过滤
     * MODULE_NAME : 前台
     * CONFIG_VALUE_TYPE : 2
     * CONFIG_VALUE_OPTIONS : 全部替换，部分替换
     * REMARK : null
     * CREATE_TIME : 2018-05-10T00:00:00
     * IS_DELETED : false
     * CREATED_BY : System
     * MODIFY_TIME : 2018-05-10T00:00:00
     * MODIFIED_BY : System
     * OfficeConfigValue : empty
     * OfficeConfigType : 全部替换
     */

    @JsonProperty
    private String CONFIG_ID;
    @JsonProperty
    private String CONFIG_NAME;
    @JsonProperty
    private String MODULE_NAME;
    @JsonProperty
    private int CONFIG_VALUE_TYPE;
    @JsonProperty
    private String CONFIG_VALUE_OPTIONS;
    @JsonProperty
    private Object REMARK;
    @JsonProperty
    private String CREATE_TIME;
    @JsonProperty
    private boolean IS_DELETED;
    @JsonProperty
    private String CREATED_BY;
    @JsonProperty
    private String MODIFY_TIME;
    @JsonProperty
    private String MODIFIED_BY;
    @JsonProperty
    private String OfficeConfigValue;
    @JsonProperty
    private String OfficeConfigType;


    public String getCONFIG_ID() { return CONFIG_ID;}

    public void setCONFIG_ID(String CONFIG_ID) { this.CONFIG_ID = CONFIG_ID;}

    public String getCONFIG_NAME() { return CONFIG_NAME;}

    public void setCONFIG_NAME(String CONFIG_NAME) { this.CONFIG_NAME = CONFIG_NAME;}

    public String getMODULE_NAME() { return MODULE_NAME;}

    public void setMODULE_NAME(String MODULE_NAME) { this.MODULE_NAME = MODULE_NAME;}

    public int getCONFIG_VALUE_TYPE() { return CONFIG_VALUE_TYPE;}

    public void setCONFIG_VALUE_TYPE(int CONFIG_VALUE_TYPE) { this.CONFIG_VALUE_TYPE = CONFIG_VALUE_TYPE;}

    public String getCONFIG_VALUE_OPTIONS() { return CONFIG_VALUE_OPTIONS;}

    public void setCONFIG_VALUE_OPTIONS(String CONFIG_VALUE_OPTIONS) { this.CONFIG_VALUE_OPTIONS = CONFIG_VALUE_OPTIONS;}

    public Object getREMARK() { return REMARK;}

    public void setREMARK(Object REMARK) { this.REMARK = REMARK;}

    public String getCREATE_TIME() { return CREATE_TIME;}

    public void setCREATE_TIME(String CREATE_TIME) { this.CREATE_TIME = CREATE_TIME;}

    public boolean isIS_DELETED() { return IS_DELETED;}

    public void setIS_DELETED(boolean IS_DELETED) { this.IS_DELETED = IS_DELETED;}

    public String getCREATED_BY() { return CREATED_BY;}

    public void setCREATED_BY(String CREATED_BY) { this.CREATED_BY = CREATED_BY;}

    public String getMODIFY_TIME() { return MODIFY_TIME;}

    public void setMODIFY_TIME(String MODIFY_TIME) { this.MODIFY_TIME = MODIFY_TIME;}

    public String getMODIFIED_BY() { return MODIFIED_BY;}

    public void setMODIFIED_BY(String MODIFIED_BY) { this.MODIFIED_BY = MODIFIED_BY;}

    public String getOfficeConfigValue() { return OfficeConfigValue;}

    public void setOfficeConfigValue(String OfficeConfigValue) { this.OfficeConfigValue = OfficeConfigValue;}

    public String getOfficeConfigType() { return OfficeConfigType;}

    public void setOfficeConfigType(String OfficeConfigType) { this.OfficeConfigType = OfficeConfigType;}

    public static class OFFICECONFIG {
        public static String FIRSTPAGEPOPUE = "诊断首页过滤";
        public static String PATIENTLISTPAGE = "诊断关键字过滤";
        public static String PATIENTDETAIPAGE = "诊断医嘱过滤";
        public static String NAMEDISPLAYED = "大屏病患中心姓名过滤";
    }

    /**
     * public static String FindOfficeConfigString(String configname, String diagnose) {
     * try {
     * if (StringUtils.isBlank(diagnose))
     * return "";
     * P_FindOfficeConfig officeConfig = Plat.getRealm().where(P_FindOfficeConfig.class).equalTo("OfficeConfigName",
     * configname).findFirst();
     * if (officeConfig != null && officeConfig.OfficeConfigValue != null) {
     * if (officeConfig.OfficeConfigValue.contains("EMPTY")) {
     * return "";
     * }
     * if (officeConfig.OfficeConfigType != null) {
     * if ("部分替换".equals(officeConfig.OfficeConfigType)) {
     * String[] ss = officeConfig.getOfficeConfigValue().split("\\|");
     * for (String str : ss) {
     * Pattern p = Pattern.compile(str);
     * Matcher m = p.matcher(diagnose);
     * StringBuilder stringBuilder = new StringBuilder();
     * for (int i = str.length(); i > 0; i--) {
     * stringBuilder.append("*");
     * }
     * diagnose = m.replaceAll(stringBuilder.toString());
     * }
     * return diagnose;
     * } else if ("全部替换".equals(officeConfig.OfficeConfigType)) {
     * StringBuilder stringBuilder = new StringBuilder();
     * for (int i = diagnose.length(); i > 0; i--) {
     * stringBuilder.append("*");
     * }
     * return stringBuilder.toString();
     * }
     * }
     * } else if (officeConfig != null && "全部替换".equals(officeConfig.OfficeConfigType)) {
     * StringBuilder stringBuilder = new StringBuilder();
     * for (int i = diagnose.length(); i > 0; i--) {
     * stringBuilder.append("*");
     * }
     * return stringBuilder.toString();
     * }
     * return diagnose;
     * } catch (Exception e) {
     * return diagnose;
     * }
     * <p>
     * }
     */

    public static int FindCallTimeConfig() {
        try {
            P_FindOfficeConfig officeConfig = null;
            List<P_FindOfficeConfig> list = MMKVUtils.readP_FindOfficeConfigList();
            for (P_FindOfficeConfig config : list) {
                if ("呼叫响应时间".equals(config.CONFIG_NAME)) {
                    officeConfig = config;
                    break;
                }
            }
            if (officeConfig != null) {
                return Integer.parseInt(officeConfig.OfficeConfigValue);
            } else {
                return 10;
            }
        } catch (Exception ignored) {
            return 10;
        }
    }

    public static String getBedQRCodeConfig() {
        try {
            P_FindOfficeConfig officeConfig = null;
            List<P_FindOfficeConfig> list = MMKVUtils.readP_FindOfficeConfigList();
            for (P_FindOfficeConfig config : list) {
                if ("床头屏是否显示巡视二维码".equals(config.CONFIG_NAME.trim())) {
                    officeConfig = config;
                    break;
                }
            }
            if (officeConfig != null) {
                return officeConfig.OfficeConfigValue;
            } else {
                return "";
            }
        } catch (Exception ignored) {
            return "";
        }
    }

    public static int getCallScreenOnTime() {
        int time = 5;
        try {
            P_FindOfficeConfig officeConfig = null;
            List<P_FindOfficeConfig> list = MMKVUtils.readP_FindOfficeConfigList();
            for (P_FindOfficeConfig config : list) {
                if ("床头屏呼叫之后延迟息屏时间(分钟)".equals(config.CONFIG_NAME.trim())) {
                    officeConfig = config;
                    break;
                }
            }
            if (officeConfig != null) {
                time = Integer.parseInt(officeConfig.OfficeConfigValue);
            }
        } catch (Exception e) {
            return time;
        }
        return time;
    }

    public static int FindWifiReconnectConfig() {
        try {
            P_FindOfficeConfig officeConfig = null;
            List<P_FindOfficeConfig> list = MMKVUtils.readP_FindOfficeConfigList();
            for (P_FindOfficeConfig config : list) {
                if ("Wifi重连周期".equals(config.CONFIG_NAME)) {
                    officeConfig = config;
                    break;
                }
            }
            if (officeConfig != null) {
                return Integer.parseInt(officeConfig.OfficeConfigValue);
            } else {
                return 5;
            }
        } catch (Exception ignored) {
            return 5;
        }
    }

    public static String FindNameConfigString(String configname, String name) {
        try {
            P_FindOfficeConfig officeConfig = new P_FindOfficeConfig();
            List<P_FindOfficeConfig> list = MMKVUtils.readP_FindOfficeConfigList();
            for (P_FindOfficeConfig config : list) {
                if (config.CONFIG_NAME.equals(configname)) {
                    officeConfig = config;
                }
            }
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
}
