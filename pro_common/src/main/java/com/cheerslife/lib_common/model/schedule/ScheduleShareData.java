package com.cheerslife.lib_common.model.schedule;

import android.content.Context;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.lib_common.Event;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;

/**
 * Author:rent
 * date:2018/12/12
 * des:排版中心分享数据
 */
public class ScheduleShareData implements Initialization, IDispose {
    private static ScheduleShareData instance;

    public static ScheduleShareData getInstance() {
        if (instance == null) {
            synchronized (ScheduleShareData.class) {
                if (instance == null) {
                    instance = new ScheduleShareData();
                    instance.init(null);
                }
            }
        }
        return instance;
    }

    @Override
    public void init(Context cx, Object... params) {
        EventUtils.regist(this);
    }

    public C_DaySchedule c_daySchedule;//当天责任分组信息

    @Subscribe()
    public void onEvent(Event.DutyGroupEvent event) {
        if (event != null) {
            c_daySchedule = event.c_daySchedule;
        }
    }

    @Override
    public void dispose() {

    }


}
