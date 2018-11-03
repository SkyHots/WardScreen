package com.cheerslife.lib_common.skin.attr;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.cheerslife.lib_common.skin.ResourceManager;
import com.cheerslife.lib_common.skin.SkinManager;


/**
 * Author:rent
 * date:2018/11/1
 * des:
 */
public enum SkinAttrType
{
    BACKGROUD("background")
            {
                @Override
                public void apply(View view, String resName)
                {
                    Drawable drawable = getResourceManager().getDrawableByName(resName);
                    if (drawable == null) return;
                    view.setBackgroundDrawable(drawable);
                }
            }, COLOR("textColor")
        {
            @Override
            public void apply(View view, String resName)
            {
                ColorStateList colorlist = getResourceManager().getColorStateList(resName);
                if (colorlist == null) return;
                ((TextView) view).setTextColor(colorlist);
            }
        }, SRC("src")
        {
            @Override
            public void apply(View view, String resName)
            {
                if (view instanceof ImageView)
                {
                    Drawable drawable = getResourceManager().getDrawableByName(resName);
                    if (drawable == null) return;
                    ((ImageView) view).setImageDrawable(drawable);
                }

            }
        };

    String attrType;

    SkinAttrType(String attrType)
    {
        this.attrType = attrType;
    }

    public String getAttrType()
    {
        return attrType;
    }


    public abstract void apply(View view, String resName);

    public ResourceManager getResourceManager()
    {
        return SkinManager.getInstance().getResourceManager();
    }

}
