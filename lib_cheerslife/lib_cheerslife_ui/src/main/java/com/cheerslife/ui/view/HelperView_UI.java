package com.cheerslife.ui.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.cheerslife.ui.R;
import com.cheerslife.utils.StringUtils;

/**
 * Author:rent
 * date:2019/2/16
 * des:
 */
public class HelperView_UI {

    public static PopupWindow showContent(Context context, View view, String content) {
        if (StringUtils.isBlank(content))
            return null;
        TextView targetView = (TextView) LayoutInflater.from(context).inflate(R.layout.libui_abs_popcontent, null);
        targetView.setText(content);
        PopupWindow popupWindow = new PopupWindow(targetView, 350, LinearLayout.LayoutParams.WRAP_CONTENT);
        popupWindow.setOutsideTouchable(true);
//        popupWindow.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
//        popupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.showAsDropDown(view);
        return popupWindow;
    }
}
