package com.cheerslife.lib_common.skin.attr;

import android.view.View;

/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public class SkinAttr
{
    String resName;
    SkinAttrType attrType;


    public SkinAttr(SkinAttrType attrType, String resName)
    {
        this.resName = resName;
        this.attrType = attrType;
    }

    public void apply(View view)
    {
        attrType.apply(view, resName);
    }
}
