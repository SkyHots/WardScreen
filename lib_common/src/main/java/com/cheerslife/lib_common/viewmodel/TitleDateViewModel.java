package com.cheerslife.lib_common.viewmodel;

import android.app.Application;
import android.arch.lifecycle.AndroidViewModel;
import android.arch.lifecycle.MutableLiveData;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;
import com.cheerslife.lib_common.Event;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AlarmUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;

/**
 * Author:rent
 * date:2018/10/31
 * des:标题栏时间vm
 */
public class TitleDateViewModel extends AndroidViewModel implements Initialization, IDispose {

    private MutableLiveData<String> mTimeLD;

    protected TitleDateViewModel(Application application) {
        super(application);
        init(application);

        Intent intent = new Intent(application, DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
        AlarmUtils.startPollingWithBroadcast(application, intent, 2000);
    }

    public MutableLiveData<String> getmYearLD() {
        if (mTimeLD == null) {
            mTimeLD = new MutableLiveData<>();
        }
        return mTimeLD;
    }

    @Override
    protected void onCleared() {
        dispose();
        super.onCleared();
        Intent intent = new Intent(getApplication(), DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
        AlarmUtils.stopPollingWithBroadcast(getApplication(), intent);
        if (LogLevel.LOG3)
            VLog.i("停止更新定時任務");
    }

    @Subscribe()
    public void onEvent(Event.DateTimeEvent event) {
        if (event != null && !StringUtils.isNullOrEmpty(event.time)) {
            mTimeLD.setValue(event.time);
        }
    }


    @Override
    public void dispose() {
        EventUtils.unregist(this);
    }

    @Override
    public void init(Context cx, Object... params) {
        EventUtils.regist(this);
    }
}
