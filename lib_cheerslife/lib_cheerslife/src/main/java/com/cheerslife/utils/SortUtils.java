package com.cheerslife.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Author:rent
 * date:2019/4/11
 * des:
 */
public class SortUtils {

    public static  LinkedHashMap LinkHashMapSort(LinkedHashMap map,Comparator<Map.Entry> comparator) {
        //先转成ArrayList集合
        ArrayList<Map.Entry<Object, Object>> list =
                new ArrayList<>(map.entrySet());

        //从小到大排序（从大到小将o1与o2交换即可）
        Collections.sort(list, comparator);

        //新建一个LinkedHashMap，把排序后的List放入
        LinkedHashMap<Object, Object> map2 = new LinkedHashMap<>();
        for (Map.Entry<Object, Object> entry : list) {
            map2.put(entry.getKey(), entry.getValue());
        }
        return map2;
    }
}
