package com.cheerslife.lib_common.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.Event;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AlarmUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;


/**
 * Author:rent
 * date:2018/10/31
 * des:标题栏时间vm
 */
public class TitleDateViewModel extends AbsAndroidViewModel {

    private MutableLiveData<String> mTimeLD;

    public TitleDateViewModel(@NonNull Application application) {
        super(application);
    }


    public MutableLiveData<String> getmYearLD() {
        if (mTimeLD == null) {
            mTimeLD = new MutableLiveData<>();
        }
        return mTimeLD;
    }

    private MutableLiveData<String> mRefresh;

    public MutableLiveData<String> getRefreshNum() {
        if (mRefresh == null) {
            mRefresh = new MutableLiveData<>();
        }
        return mRefresh;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Intent intent = new Intent(getApplication(), DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
        AlarmUtils.stopPollingWithBroadcast(getApplication(), DevicePollingReceiver.getIntent(getApplication()));
        if (LogLevel.LOG3)
            VLog.i("停止更新定時任務");
    }

    String date;
    String minutes;

    @Subscribe()
    public void onEvent(Event.DateTimeEvent event) {
        if (event != null && !StringUtils.isNullOrEmpty(event.time)) {
            if (date == null || !event.time.equals(date)) {
                getmYearLD().setValue(event.time);
                date = event.time;
            }
        }
        String mm = TimeUtils.getNowFormatTime(TimeUtils.SDF_MINITES);
        if (minutes == null || !minutes.equals(mm)) {
            minutes = mm;
            EventUtils.postEvent(new Event.MinuteTimeEvent(event.time));
        }

    }

    int i = 0;

    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onEvent(Event.HttpRefreshEvent event) {
        if (true)
            return;
        if (mRefresh != null)
            mRefresh.postValue(String.valueOf(++i));
    }


    @Override
    public void dispose() {
        EventUtils.unregist(this);
    }

    @Override
    public void init(Context cx, Object... params) {
        EventUtils.regist(this);
        AlarmUtils.startPollingWithBroadcast(cx, DevicePollingReceiver.getIntent(getApplication()), Plat.PlatConfig.POLLING);
    }
}
