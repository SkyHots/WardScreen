package com.cheerslife.lib_common.model.nursedoc;

import android.content.Context;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.model.schedule.C_DaySchedule;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;

import org.greenrobot.eventbus.Subscribe;

import java.util.List;

/**
 * Author:rent
 * date:2018/12/12
 * des:护士中心分享数据
 */
public class NurseShareData implements Initialization, IDispose {
    private static NurseShareData instance;

    public static NurseShareData getInstance() {
        if (instance == null) {
            synchronized (NurseShareData.class) {
                if (instance == null) {
                    instance = new NurseShareData();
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

    public List<C_Group> c_group = Lists.newLinkedList();//当天管床护士分组信息

    @Subscribe()
    public void onEvent(Event.NurseGroupEvent event) {
        if (event != null) {
            this.c_group.clear();
            this.c_group.addAll(event.c_group);
        }
    }

    @Override
    public void dispose() {

    }
}
