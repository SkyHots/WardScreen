package com.cheerslife.lib_common;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.widget.LinearLayout;

import com.cheerslife.lib_common.view.LineCircleView;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * Author:rent
 * date:2019/2/14
 * des:
 */
public class Helper_Common {
    public static void produceLinearLayout(Context mCtx, List<P_RemindData> dataList, LinearLayout layout) {
        if (dataList != null && dataList.size() > 0) {
            List<String> array = Lists.newArrayList();
            for (P_RemindData itemExeRecord : dataList) {
                if (itemExeRecord.getTimeRecord() != null)
                    if (DateUtils.isToday(itemExeRecord.getTimeRecord().getTime()))
                        array.add(TimeUtils.SDF_HOUR_MINITES.format(itemExeRecord.getTimeRecord()));
            }
            Object[] strings = array.toArray();
            if (strings != null && strings.length > 0) {
                layout.addView(produceLineCircleView(mCtx, strings), 0);
            }
        }
    }

    public static LineCircleView produceLineCircleView(Context mctx, Object[] strings) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(strings.length * 60, 50);
        LineCircleView circleTextView = new LineCircleView(mctx, strings);
        params.setMargins(0, 10, 0, 10);
        params.gravity = Gravity.END;
        circleTextView.setLayoutParams(params);
        return circleTextView;
    }
}
