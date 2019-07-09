package com.cheerslife.lib_common.viewmodel;

import android.arch.lifecycle.MutableLiveData;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

/**
 * Author:rent
 * date:2018/12/3
 * des:
 */
public class AbsMutableLiveData<T> extends MutableLiveData<T> {
    private static MyHandler handler = new MyHandler();

    static class MyHandler extends Handler {
        MyHandler() {
            super(Looper.myLooper());
        }

        @Override
        public void dispatchMessage(Message msg) {
            super.dispatchMessage(msg);
            if (msg != null) {
                AbsMutableLiveData liveData = (AbsMutableLiveData) msg.obj;
                if (liveData != null) {
                    if (Looper.getMainLooper().getThread() != Thread.currentThread())
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                liveData.setValue(liveData.t);
                            }
                        });
                    else
                        liveData.setValue(liveData.t);
                }
            }
        }
    }

    T t;

    @Override
    public void postValue(T value) {
        handler.removeMessages(hashCode());
        t = value;
        handler.sendMessageDelayed(Message.obtain(handler, hashCode(), this), 800);
    }

    @Override
    protected void onActive() {
        super.onActive();
    }

    @Override
    protected void onInactive() {
        super.onInactive();
        handler.removeMessages(hashCode());
    }
}
