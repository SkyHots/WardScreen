package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.view.MenuCustomLinear;
import com.cheerslife.tv.pro_nursing.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class NurseMenuCustomLinear extends MenuCustomLinear {
    public NurseMenuCustomLinear(Context context) {
        super(context);
    }

    public NurseMenuCustomLinear(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public NurseMenuCustomLinear(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public NurseMenuCustomLinear(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    @Override
    protected void init(AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super.init(attrs, defStyleAttr, defStyleRes);
    }
}
