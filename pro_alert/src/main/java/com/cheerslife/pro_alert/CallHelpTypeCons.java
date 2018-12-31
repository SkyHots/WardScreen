package com.cheerslife.pro_alert;

import android.graphics.Color;
import android.text.TextUtils;

public enum CallHelpTypeCons {
    NONE(0, "", "", ""),
    CHANGE_INFUSION(1, "换液", "&#xe9b8;", "#0088CC"),
    UNCOMFORTABLE(2, "身体不适", "&#xe90b;", "#E77F22"),
    QUESTION(3, "咨询问题", "&#xe90c;", "#27AF60"),
    ASK_FOR_HELP(4, "请求帮助", "&#xe90d;", "#8E46AC");

    private int type;
    private String text;
    private String icon;
    private int color;

    CallHelpTypeCons(int type, String text, String icon, String color) {
        this.text = text;
        this.type = type;
        this.icon = icon;
        if (!TextUtils.isEmpty(color)) {
            this.color = Color.parseColor(color);
        }
    }

    public int type() {
        return type;
    }

    public String text() {
        return text;
    }

    public String icon() {
        return icon;
    }

    public int color() {
        return color;
    }
}
