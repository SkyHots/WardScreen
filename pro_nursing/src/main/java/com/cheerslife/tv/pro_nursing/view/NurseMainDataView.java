package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.graphics.Color;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class NurseMainDataView extends ScrollView {
    private List<NurseSubItem> mList;

    private LayoutInflater layoutInflater;
    private LinearLayout mLayout;

    public NurseMainDataView(Context context) {
        super(context);
        layoutInflater = LayoutInflater.from(context);
        mLayout = new LinearLayout(context);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        mLayout.setOrientation(LinearLayout.VERTICAL);
        addView(mLayout, layoutParams);
    }

    public NurseMainDataView(Context context, @NonNull List<NurseSubItem> nurseItemList) {
        super(context);
        this.mList = nurseItemList;
        setDataShow(mList);
    }

    public NurseMainDataView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public NurseMainDataView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public NurseMainDataView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public void setDataShow(@NonNull List<NurseSubItem> nurseItemList) {
        this.mList = nurseItemList;
        mLayout.removeAllViews();
        boolean isFirst = true;
        for (NurseSubItem item : mList) {
            if (!isFirst) {
                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        1);
                View gb = new View(getContext());
                gb.setBackgroundColor(getResources().getColor(R.color.libcom_split_linecolor, null));
                mLayout.addView(gb, param);
            }
            createRow(item.getName());
            isFirst = false;

        }
    }

    private void createRow(String name) {
        LinearLayout layout = (LinearLayout) layoutInflater.inflate(R.layout.nurse_home_maindata_item, null, false);
        TextView maindata_item_name = layout.findViewById(R.id.maindata_item_name);
        maindata_item_name.setText(name);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                DisplayUtils.dip2px(getContext(), 29));
        mLayout.addView(layout, layoutParams);

        layoutInflater.inflate(R.layout.nurse_home_maindata_item_single, null, false);

    }

}
