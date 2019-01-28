package com.cheerslife.utils;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Json Utils
 *
 * @author rent 2016-5-12
 */
public class JsonUtils {

    protected static ObjectMapper omMapper;

    static {
        omMapper = new ObjectMapper();
        omMapper.setLocale(Locale.getDefault());
        // 忽略空字段
        omMapper.setSerializationInclusion(Include.NON_NULL);
        // 设置默认时区
        omMapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
    }

    private JsonUtils() {
    }

    public static String pojo2Json(Object pojo) throws Exception {
        String res = null;
        res = omMapper.writeValueAsString(pojo);
        return res;
    }

    public static <T> T json2Pojo(String json, Class<T> clazz) throws Exception {
        T pojo = null;
        pojo = omMapper.readValue(json, clazz);
        return pojo;
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> json2List(String json, Class<T> clazz) throws IOException {
        List<T> list = null;
        JavaType javaType = getCollectionType(ArrayList.class, clazz);
        list = omMapper.readValue(json, javaType);
        return list;
    }

    // -------------------------------------------------------------------------------
    //
    // -------------------------------------------------------------------------------


    @SuppressWarnings("deprecation")
    private static JavaType getCollectionType(Class<?> collectionClass,
                                              Class<?>... elementClasses) {
        return omMapper.getTypeFactory().constructParametricType(
                collectionClass, elementClasses);
    }

    //json转map<String,String>
    public static Map jsonStrToMap(String json) {
        try {
            return omMapper.readValue(json, HashMap.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    //json转map<String,Pojo>
    public static Map jsonPojoToMap(String json, Class clazz) {
        JavaType jvt = omMapper.getTypeFactory().constructParametricType(HashMap.class, String.class, clazz);
        try {
            return omMapper.readValue(json, jvt);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    //map转json
    public static String mapToJson(Map map) {
        try {
            return omMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
        }
        return null;
    }


    // -------------------------------------------------------------------------------
    //
    // -------------------------------------------------------------------------------

}
