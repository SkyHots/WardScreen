package com.cheerslife.tv.pro_nursing.view.hellocharts.listener;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.BubbleValue;

public interface BubbleChartOnValueSelectListener extends OnValueDeselectListener {

    public void onValueSelected(int bubbleIndex, BubbleValue value);

}
