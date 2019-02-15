package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.support.annotation.Nullable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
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

/**
 * Author:rent
 * date:2018/11/8
 * des:
 */
public class NurseUnMainRecycleView extends LinearLayout {
    private LayoutInflater layoutInflater;
    private LinearLayout mLayout = this;
    Resources resources;
    NurseItemViewModel nurseItemViewModel;

    public NurseUnMainRecycleView(Context context, NurseItemViewModel viewModel) {
        super(context);
        resources = context.getResources();
        layoutInflater = LayoutInflater.from(context);
        nurseItemViewModel = viewModel;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        setOrientation(LinearLayout.VERTICAL);
        setBackground(getResources().getDrawable(R.drawable.libcom_shape_meue_content, null));
    }


    public NurseUnMainRecycleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public NurseUnMainRecycleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    List<NurseItem.NurseItemContent> itemContentList;

    public void setDataShow(List<NurseItem.NurseItemContent> nurseItemList) {
        if (nurseItemList == null)
            return;
        this.itemContentList = nurseItemList;
        mLayout.removeAllViews();
        boolean isFirst = true;
        for (NurseItem.NurseItemContent item : itemContentList) {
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

    private void createRow(NurseItem.NurseItemContent item) {
        LinearLayout layout = (LinearLayout) layoutInflater.inflate(R.layout.nurse_home_maindata_item, null, false);
        TextView maindata_item_name = layout.findViewById(R.id.maindata_item_name);
        maindata_item_name.setText(item.getName());
        maindata_item_name.setTextColor(item.getTitleColor());
        CircleTextView total = layout.findViewById(R.id.maindata_item_total);
        total.setVisibility(VISIBLE);
        total.setText(String.valueOf(item.getTotalNum()));
        total.setTextColor(getResources().getColor(R.color.libui_White, null));
        total.setBackgroundColor(Color.parseColor("#829BA7"));
        short lines = item.getRowLines() > 0 ? item.getRowLines() : 1;
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                DisplayUtils.dip2px(getContext(), 29 * lines));
        mLayout.addView(layout, layoutParams);

        GridLayout maindata_item_layout = layout.findViewById(R.id.maindata_item_layout);
        maindata_item_layout.setRowCount(lines);
        pdateBedContent(item, lines, (short) 0, maindata_item_layout);
        short size = (short) item.getPatients().size();
        if (size > 0) {
            TextView textView = layout.findViewById(R.id.maindata_item_circletv);
            textView.setVisibility(VISIBLE);
            String sum = String.valueOf((int) Math.ceil((float) size / (lines * 6)));
            textView.setText("1/" + sum);
            textView.setBackgroundColor(getResources().getColor(R.color.libcom_theme_menuetitlebg_cheers_skin, null));
            textView.setTextColor(item.getTitleColor());
            textView.setVisibility(VISIBLE);
            textView.setTag(0);
            textView.setOnClickListener(v -> {
                Integer index = (Integer) v.getTag();
                short next_pos = (short) (index + lines * 6);
                if (next_pos >= size)
                    next_pos = 0;
                textView.setTag((int) next_pos);
                pdateBedContent(item, lines, next_pos, maindata_item_layout);
                int molecule = next_pos / (lines * 6) + 1;
                textView.setText(molecule + "/" + sum);
            });
        }else{
            TextView textView = layout.findViewById(R.id.maindata_item_circletv);
            textView.setVisibility(GONE);
        }
    }


    private void pdateBedContent(NurseItem.NurseItemInterface item, short lines, short start, GridLayout maindata_item_layout) {
        maindata_item_layout.removeAllViews();
        for (short j = start; j < item.getPatients().size() && j < (start + lines * 6); j++) {
            P_Patient patient = item.getPatients().get(j);
            short index = (short) item.getPatients().indexOf(patient);
            NurseItemTextView textView = (NurseItemTextView) layoutInflater.inflate(R.layout.nurse_maindata_content_gridlayout, maindata_item_layout, false);
            GridLayout.LayoutParams params1 = (GridLayout.LayoutParams) textView.getLayoutParams();
            params1.width = DisplayUtils.dip2px(getContext(), 45);
            if ((index + 1) % 6 == 0) {
                params1.width = DisplayUtils.dip2px(getContext(), 35);
                textView.setLayoutParams(params1);
            }
            if (lines > 1)
                textView.setPadding(0, 15, 0, 0);
            textView.setGravity(Gravity.CENTER_VERTICAL);
            maindata_item_layout.addView(textView);
            textView.setText(patient.getBedNO());
            ColorStateList states = new ColorStateList(new int[][]{new int[]{android.R.attr.state_pressed},
                    new int[]{-android.R.attr.state_pressed}}, new int[]{Color.BLACK, item.getBedColor()});
            textView.setTextColor(states);
            textView.setOnClickListener(view -> {
                if (!ButtonUtils.isButtonLock(500) && patient.getUUID() != 0)
                    MainPopueWindow.show(getContext(), textView, patient.getUUID(), item, nurseItemViewModel);
            });
        }
    }
}
