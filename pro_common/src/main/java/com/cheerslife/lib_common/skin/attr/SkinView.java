package com.cheerslife.lib_common.skin.attr;

import android.view.View;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public class SkinView
{
//    SoftReference<View> viewRef;
    View view ;
    List<SkinAttr> attrs;

    public SkinView(View view, List<SkinAttr> skinAttrs)
    {
        this.view = view;
        this.attrs = skinAttrs;
    }

    public void apply()
    {
       // View view = viewRef.get();
        if (view == null) return;

        for (SkinAttr attr : attrs)
        {
            attr.apply(view);
        }
    }
}
