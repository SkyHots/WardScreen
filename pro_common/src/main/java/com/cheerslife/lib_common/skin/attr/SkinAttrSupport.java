package com.cheerslife.lib_common.skin.attr;

import android.content.Context;
import android.util.AttributeSet;


import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.skin.constant.SkinConfig;
import com.cheerslife.utils.VLog;

import java.util.ArrayList;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public class SkinAttrSupport {
    public static List<SkinAttr> getSkinAttrs(AttributeSet attrs, Context context) {
        List<SkinAttr> skinAttrs = new ArrayList<SkinAttr>();
        SkinAttr skinAttr = null;
        for (int i = 0; i < attrs.getAttributeCount(); i++) {
            String attrName = attrs.getAttributeName(i);
            String attrValue = attrs.getAttributeValue(i);

            SkinAttrType attrType = getSupprotAttrType(attrName);
            if (attrType == null) continue;

            if (attrValue.startsWith("@")) {
                int id = Integer.parseInt(attrValue.substring(1));
                String entryName = null;
                try {
                    entryName = context.getResources().getResourceEntryName(id);
                } catch (Exception e) {
                    entryName="";
                    if (LogLevel.LOG2)
                        VLog.e("attrName = " + attrName + "  attrValue = " + attrValue);
                }
//                if (LogLevel.LOG2)
//                    VLog.e("entryName = " + entryName);
                if (entryName.endsWith(SkinConfig.ATTR_PREFIX)) {
                    skinAttr = new SkinAttr(attrType, entryName);
                    skinAttrs.add(skinAttr);
                }
            }
        }
        return skinAttrs;

    }

    private static SkinAttrType getSupprotAttrType(String attrName) {
        for (SkinAttrType attrType : SkinAttrType.values()) {
            if (attrType.getAttrType().equals(attrName))
                return attrType;
        }
        return null;
    }

}
