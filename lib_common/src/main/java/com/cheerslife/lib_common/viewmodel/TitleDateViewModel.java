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
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.AlarmUtils;
import com.cheerslife.utils.api.TimeUtils;

/**
 * Author:rent
 * date:2018/10/31
 * des:标题栏时间vm
 */
public class TitleDateViewModel extends AndroidViewModel {

    private MutableLiveData<String> mTimeLD;

    protected TitleDateViewModel(Application application) {
        super(application);


        Intent intent = new Intent(application, DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
//        AlarmUtils.startPollingWithBroadcast(application, intent, 2000);
    }

    public MutableLiveData<String> getmYearLD() {
        if (mTimeLD == null) {
            mTimeLD = new MutableLiveData<>();
        }
        return mTimeLD;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        Intent intent = new Intent(getApplication(), DevicePollingReceiver.class);
        intent.setAction(DevicePollingReceiver.class.getName());
        AlarmUtils.stopPollingWithBroadcast(getApplication(), intent);
        if (LogLevel.LOG3)
            VLog.i("停止更新定時任務");
    }
}
