package com.cheerslife.lib_common.viewmodel;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.Event;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AlarmUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

/**
 * Author:rent
 * date:2018/11/2
 * des:
 */
public class DevicePollingReceiver extends BroadcastReceiver {

    static public Intent getIntent(Context cx) {
        Intent intent = new Intent(cx, DevicePollingReceiver.class);
        intent.setAction("com.cheerslife.lib_common.viewmodel.DevicePollingReceiver");
        return intent;
    }

//     head_page_titlebar.updateRightFrameDate(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES),
//            TimeUtils.getNowWeek(), TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));

    @Override
    public void onReceive(Context cx, Intent i) {

        StringBuilder stringBuffer = new StringBuilder();
        stringBuffer.append(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES) + ",")
                .append(TimeUtils.getNowWeek() + ",")
                .append(TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));
        int seconds = Integer.parseInt(TimeUtils.getNowFormatTime(TimeUtils.SDF_SECONDS));
//        mTimeLD.setValue(stringBuffer.toString());
        EventUtils.postEvent(new Event.DateTimeEvent(stringBuffer.toString()));
        if (LogLevel.LOG3)
            VLog.i("下一个轮训剩余seconds:" + (61 - seconds));

        if (Build.VERSION.SDK_INT >= 19) {
            AlarmUtils.startPollingWithBroadcast(Plat.app,
                    DevicePollingReceiver.this.getIntent(Plat.app),
                    1000 * (61 - seconds));
            if (LogLevel.LOG2)
                VLog.i("polling", "polling-------------once");
        }
    }


}
