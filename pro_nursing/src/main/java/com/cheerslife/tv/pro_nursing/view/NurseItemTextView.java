package com.cheerslife.tv.pro_nursing.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.support.annotation.Nullable;
import android.text.format.DateUtils;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.cheerslife.lib_common.Helper_Common;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import java.util.Date;
import java.util.List;

import io.realm.Sort;

/**
 * Author:rent
 * date:2019/2/14
 * des:
 */
public class NurseItemTextView extends LinearLayout {
    Context mCtx;

    public NurseItemTextView(Context context) {
        super(context);
        mCtx = context;
        init();
    }

    public NurseItemTextView(Context context,  AttributeSet attrs) {
        super(context, attrs);
        mCtx = context;
        init();
    }

    public NurseItemTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mCtx = context;
        init();
    }

    public NurseItemTextView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        mCtx = context;
        init();
    }

    TextView mTextView;

    private void init() {
        setOrientation(LinearLayout.HORIZONTAL);
        mTextView = new TextView(mCtx);
        setRemindData(null,null);
    }

    public void setTextSize(int textSize) {
        mTextView.setTextSize(textSize);
    }

    public void setText(String bed) {
        mTextView.setText(bed);
    }

    public void setTextColor(ColorStateList states) {
        mTextView.setTextColor(states);
    }

    public void setOnClickListener(@Nullable OnClickListener l) {
        mTextView.setOnClickListener(l);
    }

    public void setRemindData(P_Patient patient, String PeriodID) {
        if(true){
            addView(mTextView,0);
            return;
        }
        if(false){
            List<P_RemindData> itemExeRecords = Plat.getRealm().where(P_RemindData.class).equalTo("InHosID", patient.getInHosID())
                    .equalTo("InHosTimes", patient.getInHosTimes())
                    .equalTo("PeriodID", PeriodID)
                    .equalTo("OfficeID", Plat.OFFICEID).sort("TimeRecord", Sort.ASCENDING).equalTo("isNew", true).findAll();
        }
        List<P_RemindData> dataList = Lists.newArrayList();
        for (int index = 0; index < 3; index++) {
            P_RemindData remindData = new P_RemindData();
            remindData.setTimeRecord(new Date());
            dataList.add(remindData);
        }

        if (dataList != null && dataList.size() > 0) {
            List<String> array = Lists.newArrayList();
            for (P_RemindData itemExeRecord : dataList) {
                if (itemExeRecord.getTimeRecord() != null)
                    if (DateUtils.isToday(itemExeRecord.getTimeRecord().getTime()))
                        array.add(TimeUtils.SDF_HOUR_MINITES.format(itemExeRecord.getTimeRecord()));
            }
            Object[] strings = array.toArray();
            if (strings != null && strings.length > 0) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(90, 40);
                LineCircleView circleTextView = new LineCircleView(getContext(), strings);
                params.setMargins(0, 0, 0, 0);
                circleTextView.setLayoutParams(params);
                addView(circleTextView, 0);
                circleTextView.setOnClickListener(view->{
                    LineCircleView circleView = new LineCircleView(getContext(), strings);
                    PopupWindow popupWindow=new PopupWindow(circleView,strings.length*30,40);
                    popupWindow.setOutsideTouchable(true);
                    popupWindow.setBackgroundDrawable(getResources().getDrawable(R.drawable.nurse_shape_popuewin_drawable,null));
                    popupWindow.showAsDropDown(circleTextView);
                });
            }
        }
        addView(mTextView,0);
    }

}
