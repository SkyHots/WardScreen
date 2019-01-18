package com.cheerslife.tv.pro_nursing.view.hellocharts.formatter;

import com.cheerslife.tv.pro_nursing.view.hellocharts.model.SliceValue;


public interface PieChartValueFormatter {

    public int formatChartValue(char[] formattedValue, SliceValue value);
}
