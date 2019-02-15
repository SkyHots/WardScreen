package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.cheerslife.lib_common.view.CircleTextView;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.tv.pro_nursing.viewmodel.NurseItemViewModel;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.api.DisplayUtils;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class NurseMainDataView extends ScrollView {
    private LayoutInflater layoutInflater;
    private LinearLayout mLayout;

    public NurseMainDataView(Context context) {
        super(context);
        setVerticalFadingEdgeEnabled(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
        setFadingEdgeLength(0);
        layoutInflater = LayoutInflater.from(context);
        mLayout = new LinearLayout(context);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        mLayout.setOrientation(LinearLayout.VERTICAL);
        addView(mLayout, layoutParams);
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

    TreeSet<NurseItem.NurseItemInterface> itemContentList;
    NurseItemViewModel viewModel;

    public void setDataShow(TreeSet<NurseItem.NurseItemInterface> nurseItemList, NurseItemViewModel model) {
        if (nurseItemList == null)
            return;
        viewModel = model;
        this.itemContentList = nurseItemList;
        mLayout.removeAllViews();
        boolean isFirst = true;
        for (NurseItem.NurseItemInterface item : itemContentList) {
            if (!isFirst) {
                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        1);
                View gb = new View(getContext());
                gb.setBackgroundColor(getResources().getColor(R.color.libcom_split_linecolor, null));
                mLayout.addView(gb, param);
            }
            createRow(item);
            isFirst = false;

        }
    }

    private void createRow(NurseItem.NurseItemInterface item) {
        LinearLayout layout = (LinearLayout) layoutInflater.inflate(R.layout.nurse_home_maindata_item, null, false);
        TextView maindata_item_name = layout.findViewById(R.id.maindata_item_name);
        maindata_item_name.setText(item.getName());
        maindata_item_name.setTextColor(item.getTitleColor());
        CircleTextView total = layout.findViewById(R.id.maindata_item_total);

        total.setText(String.valueOf(item.getTotalNum()));
        total.setBackgroundColor(item.getTitleColor());
        total.setVisibility(VISIBLE);
        short lines = item.getRowLines() > 0 ? item.getRowLines() : 1;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                DisplayUtils.dip2px(getContext(), 29 * lines));
        mLayout.addView(layout, layoutParams);

        GridLayout maindata_item_layout = layout.findViewById(R.id.maindata_item_layout);
        maindata_item_layout.setColumnCount(8);
        maindata_item_layout.setRowCount(lines);
        pdateBedContent(item, lines, (short) 0, maindata_item_layout);
        short size = (short) item.getPatients().size();
        if (size > 0) {
            TextView textView = layout.findViewById(R.id.maindata_item_circletv);
            textView.setVisibility(VISIBLE);
            String sum = String.valueOf((int) Math.ceil((float) size / (lines * 8)));
            textView.setText("1/" + sum);
            textView.setBackgroundColor(getResources().getColor(R.color.libcom_theme_menuetitlebg_cheers_skin, null));
            textView.setTextColor(item.getTitleColor());
            textView.setVisibility(VISIBLE);
            textView.setTag(0);
            textView.setOnClickListener(v -> {
                Integer index = (Integer) v.getTag();
                short next_pos = (short) (index + lines * 8);
                if (next_pos >= size)
                    next_pos = 0;
                textView.setTag((int) next_pos);
                pdateBedContent(item, lines, next_pos, maindata_item_layout);
                int molecule = next_pos / (lines * 8) + 1;
                textView.setText(molecule + "/" + sum);
            });
        }else{
            TextView textView = layout.findViewById(R.id.maindata_item_circletv);
            textView.setVisibility(GONE);
        }
    }

    private void pdateBedContent(NurseItem.NurseItemInterface item, short lines, short start, GridLayout maindata_item_layout) {
        maindata_item_layout.removeAllViews();
        for (short j = start; j < item.getPatients().size() && j < (start + lines * 8); j++) {
            P_Patient patient = item.getPatients().get(j);
            short index = (short) item.getPatients().indexOf(patient);
            NurseItemTextView textView = (NurseItemTextView) layoutInflater.inflate(R.layout.nurse_maindata_content_gridlayout, maindata_item_layout, false);
            GridLayout.LayoutParams params1 = (GridLayout.LayoutParams) textView.getLayoutParams();
            if (lines > 1)
                params1.setMargins(1, 20, 0, 0);
            if ((index + 1) % 8 == 0) {
                params1.width = DisplayUtils.dip2px(getContext(), 65);
                textView.setLayoutParams(params1);
            }
            maindata_item_layout.addView(textView);
            textView.setText(patient.getBedNO());
            ColorStateList states = new ColorStateList(new int[][]{new int[]{android.R.attr.state_pressed},
                    new int[]{-android.R.attr.state_pressed}}, new int[]{Color.BLACK, item.getBedColor()});
            textView.setTextColor(states);
            textView.setOnClickListener(view -> {
                if (!ButtonUtils.isButtonLock(500))
                    MainPopueWindow.show(getContext(), view, patient.getUUID(), item, viewModel);
            });

        }
    }


}
