package com.cheerslife.lib_common.viewmodel;

import android.app.Application;
import android.arch.lifecycle.AndroidViewModel;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.support.annotation.NonNull;

import com.cheerslife.interfaces.IDispose;
import com.cheerslife.interfaces.Initialization;

/**
 * Author:rent
 * date:2018/11/6
 * des:
 */
public abstract class AbsAndroidViewModel extends AndroidViewModel implements Initialization, IDispose {
    public AbsAndroidViewModel(@NonNull Application application) {
        super(application);
        init(application);
    }

    @Override
    protected void onCleared() {
        dispose();
        super.onCleared();
    }
}
