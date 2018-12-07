package com.cheerslife.tv.pro_nursedoc.view;

import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.cheerslife.lib_common.view.MenuCustomLinear;
import com.cheerslife.tv.pro_nursedoc.R;


/**
 * Author:rent
 * date:2018/11/21
 * des:
 */
public class DoctorInforationMenu extends MenuCustomLinear {
    public DoctorInforationMenu(Context context) {
        super(context);
    }

    public DoctorInforationMenu(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public DoctorInforationMenu(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public DoctorInforationMenu(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super.init(attrs, defStyleAttr, defStyleRes);
    }

    @Override
    protected View getContentView() {
        LayoutInflater layoutInflater = LayoutInflater.from(getContext());
        return layoutInflater.inflate(R.layout.nudoc_menu_docinfo_menu, null);
    }

}
