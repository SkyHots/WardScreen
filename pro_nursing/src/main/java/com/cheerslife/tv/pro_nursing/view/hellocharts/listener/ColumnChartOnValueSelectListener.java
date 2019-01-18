package com.cheerslife.tv.pro_nursing.view.hellocharts.listener;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.SubcolumnValue;

public interface ColumnChartOnValueSelectListener extends OnValueDeselectListener {

    public void onValueSelected(int columnIndex, int subcolumnIndex, SubcolumnValue value);

}
