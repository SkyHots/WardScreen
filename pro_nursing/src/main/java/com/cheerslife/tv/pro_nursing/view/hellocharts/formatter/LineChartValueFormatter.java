package com.cheerslife.tv.pro_nursing.view.hellocharts.formatter;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.PointValue;


public interface LineChartValueFormatter {

    public int formatChartValue(char[] formattedValue, PointValue value);
}
