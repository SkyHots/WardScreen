package com.cheerslife.tv.pro_nursing.view.hellocharts.formatter;

import com.cheerslife.tv.pro_nursing.view.hellocharts.model.BubbleValue;


public interface BubbleChartValueFormatter {

    public int formatChartValue(char[] formattedValue, BubbleValue value);
}
