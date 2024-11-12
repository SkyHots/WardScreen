package com.cheerslife.plat;

import com.cheerslife.plat.pojos.own.P_ColorConfig;
import com.cheerslife.plat.pojos.own.P_FindOfficeConfig;
import com.cheerslife.plat.pojos.own.SystemConfig;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.plat.pojos.own.door.P_DoorIntro;
import com.cheerslife.plat.pojos.own.door.P_PatientMatter;
import com.cheerslife.plat.pojos.own.door.P_PatientStat;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tencent.mmkv.MMKV;

import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2020/02/19
 *     desc   :
 * </pre>
 */
public class MMKVUtils {

    public static void test() {

    }

    public static void writeLastRebootTime(String time) {
        MMKV mmkv = MMKV.defaultMMKV();
        mmkv.encode("LastRebootTime", time);
    }

    public static String readLastRebootTime() {
        MMKV mmkv = MMKV.defaultMMKV();
        return mmkv.decodeString("LastRebootTime");
    }

    public static void writeOperationStatus(String state) {
        MMKV mmkv = MMKV.defaultMMKV();
        mmkv.encode("OperationStatus", state);
    }

    public static String readOperationStatus() {
        MMKV mmkv = MMKV.defaultMMKV();
        return mmkv.decodeString("OperationStatus");
    }

    public static void writeSystemConfigList(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("SystemConfig", json);
    }

    public static List<SystemConfig> readSystemConfigList() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("SystemConfig");
        List<SystemConfig> list = new Gson().fromJson(json, new TypeToken<List<SystemConfig>>() {
        }.getType());
        return list;
    }

    public static void writeP_ColorConfigList(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_ColorConfig", json);
    }

    public static List<P_ColorConfig> readP_ColorConfigList() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_ColorConfig");
        List<P_ColorConfig> list = new Gson().fromJson(json, new TypeToken<List<P_ColorConfig>>() {
        }.getType());
        return list;
    }

    public static void writeP_FindOfficeConfigList(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_FindOfficeConfig", json);
    }

    public static List<P_FindOfficeConfig> readP_FindOfficeConfigList() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_FindOfficeConfig");
        List<P_FindOfficeConfig> list = new Gson().fromJson(json, new TypeToken<List<P_FindOfficeConfig>>() {
        }.getType());
        return list;
    }

    public static void writeP_DoorBed(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_DoorBed", json);
    }

    public static P_DoorBed readP_DoorBed() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_DoorBed");
        P_DoorBed list = new Gson().fromJson(json, P_DoorBed.class);
        return list;
    }

    public static void writeP_DoorBed2(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_DoorBed2", json);
    }

    public static List<P_DoorBed> readP_DoorBed2() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_DoorBed2");
        List<P_DoorBed> list = new Gson().fromJson(json, new TypeToken<List<P_DoorBed>>() {
        }.getType());
        return list == null ? new ArrayList<>() : list;
    }

    public static void writeP_PatientMatter(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_PatientMatter", json);
    }

    public static List<P_PatientMatter> readP_PatientMatter() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_PatientMatter");
        List<P_PatientMatter> list = new Gson().fromJson(json, new TypeToken<List<P_PatientMatter>>() {
        }.getType());
        return list == null ? new ArrayList<>() : list;
    }

    public static void writeP_PatientStat(String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_PatientStat", json);
    }

    public static P_PatientStat readP_PatientStat() {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_PatientStat");
        P_PatientStat list = new Gson().fromJson(json, P_PatientStat.class);
        return list;
    }

    public static void writeP_DoorIntroList(String type, String json) {
        MMKV mmkv = MMKV.defaultMMKV();
        boolean b = mmkv.encode("P_DoorIntro" + type, json);
    }

    public static List<P_DoorIntro> readP_DoorIntroList(String type) {
        MMKV mmkv = MMKV.defaultMMKV();
        String json = mmkv.decodeString("P_DoorIntro" + type);
        List<P_DoorIntro> list = new Gson().fromJson(json, new TypeToken<List<P_DoorIntro>>() {
        }.getType());
        return list;
    }
}
