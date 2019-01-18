package com.cheerslife.tv.pro_nursing.view.hellocharts.listener;


import com.cheerslife.tv.pro_nursing.view.hellocharts.model.PointValue;
import com.cheerslife.tv.pro_nursing.view.hellocharts.model.SubcolumnValue;

public interface ComboLineColumnChartOnValueSelectListener extends OnValueDeselectListener {

    public void onColumnValueSelected(int columnIndex, int subcolumnIndex, SubcolumnValue value);

    public void onPointValueSelected(int lineIndex, int pointIndex, PointValue value);

}
