package com.cheerslife.tv.pro_nursing.view.hellocharts.listener;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.SliceValue;


public interface PieChartOnValueSelectListener extends OnValueDeselectListener {

    public void onValueSelected(int arcIndex, SliceValue value);

}
