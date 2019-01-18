package com.cheerslife.tv.pro_nursing.view.hellocharts.listener;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.PointValue;

public interface LineChartOnValueSelectListener extends OnValueDeselectListener {

    public void onValueSelected(int lineIndex, int pointIndex, PointValue value);

}
