package com.cheerslife.tv.pro_nursing.view.hellocharts.formatter;

import com.cheerslife.tv.pro_nursing.view.hellocharts.model.SubcolumnValue;


public interface ColumnChartValueFormatter {

    public int formatChartValue(char[] formattedValue, SubcolumnValue value);

}
