package com.cheerslife.lib_common.viewmodel;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.Event;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AlarmUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Author:rent
 * date:2018/11/2
 * des:
 */
public class DevicePollingReceiver extends BroadcastReceiver {

    static public Intent getIntent(Context cx) {
        Intent intent = new Intent(cx, DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
        return intent;
    }

    //     head_page_titlebar.updateRightFrameDate(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES),
//            TimeUtils.getNowWeek(), TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));
    static ExecutorService singleThreadPool = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context cx, Intent i) {
        if (LogLevel.LOG1)
            Log.i("polling", System.currentTimeMillis() + "  onReceive  " + Plat.IsSecondPage);
        StringBuilder stringBuffer = new StringBuilder();
        stringBuffer.append(TimeUtils.getNowFormatTime(TimeUtils.SDF_HOUR_MINITES) + ",")
                .append(TimeUtils.getNowWeek() + ",")
                .append(TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE_2));
//        mTimeLD.setValue(stringBuffer.toString());
        singleThreadPool.execute(() -> {
            EventUtils.postEvent(new Event.DateTimeEvent(stringBuffer.toString()));
        });
        if (LogLevel.LOG3)
            Log.i("polling", stringBuffer.toString());
        if (Build.VERSION.SDK_INT >= 19) {
            AlarmUtils.startPollingWithBroadcast(Plat.app,
                    DevicePollingReceiver.this.getIntent(Plat.app),
                    Plat.BuildConfig.POLLING);
        }
    }


}
