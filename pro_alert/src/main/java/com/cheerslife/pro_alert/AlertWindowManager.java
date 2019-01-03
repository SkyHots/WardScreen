package com.cheerslife.pro_alert;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.observer.AbsObserver;
import com.cheerslife.pro_alert.observer.IEventListener;
import com.cheerslife.pro_alert.observer.IOTEventObserver;
import com.cheerslife.pro_alert.observer.NotifyEventObserver;
import com.cheerslife.pro_alert.observer.NurseEventObserver;
import com.cheerslife.pro_alert.observer.SystemEventObserver;
import com.cheerslife.pro_alert.subscriber.CallEventSubscriber;
import com.cheerslife.pro_alert.subscriber.ICallEventListener;

import java.util.List;

public class AlertWindowManager {
    private static final String TAG = "AlertWindowManager";
    private ActivityCallback mCallback;
    private WindowViewHolder mViewHolder;
    private CallEventSubscriber subscriber;
    private AbsObserver nurseObserver;
    private AbsObserver iotObserver;
    private AbsObserver notifyObserver;
    private AbsObserver systemObserver;

    private boolean hasInit = false;

    private AlertWindowManager() {
    }

    public static AlertWindowManager getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {

        private static final AlertWindowManager INSTANCE = new AlertWindowManager();
    }

    public boolean hasInit() {
        return hasInit;
    }

    public void init(Application application, Activity activity) {
        hasInit = true;
        mCallback = new ActivityCallback();
        mViewHolder = new WindowViewHolder(application);
        initCallEventListener();

        nurseObserver = new NurseEventObserver(new NurseEventListener());
        iotObserver = new IOTEventObserver(new IOTEventListener());
        notifyObserver = new NotifyEventObserver(new NotifyEventListener());
        systemObserver = new SystemEventObserver(new SystemEventListener());
        SubscriberManager.getInstance().subscribe(subscriber);
        if (activity != null) {
            mViewHolder.forwardTouchEvent(activity);
        }
        application.registerActivityLifecycleCallbacks(mCallback);
    }

    private void initCallEventListener() {
        subscriber = new CallEventSubscriber();
        ICallEventListener callEventListener = new ICallEventListener() {
            @Override
            public void onNewCallEnter(CallEventEntity event) {
                mViewHolder.onNewCallEnter(event);
            }

            @Override
            public void onCallRepeat(CallEventEntity event) {
                mViewHolder.onCallRepeat(event);
            }

            @Override
            public void onCallCancel(CallEventEntity event) {
                mViewHolder.onCallCancel(event);
            }

            @Override
            public void onCallTypeChanged(CallEventEntity event) {
                mViewHolder.onCallTypeChanged(event);
            }
        };
        subscriber.setCallEventListener(callEventListener);
    }

    public void release(Application application) {
        application.unregisterActivityLifecycleCallbacks(mCallback);
        SubscriberManager.getInstance().unsubscribe(subscriber);
        nurseObserver.unObserver();
        iotObserver.unObserver();
        notifyObserver.unObserver();
        systemObserver.unObserver();
    }

    private class NurseEventListener implements IEventListener<P_NurseMessagePojo> {
        @Override
        public void onEventEnter(List<P_NurseMessagePojo> entities) {
            mViewHolder.onNewNurseMessageEnter(entities);
        }

        @Override
        public void onEventChanged(List<P_NurseMessagePojo> entities) {
        }

        @Override
        public void onEventCancel(List<P_NurseMessagePojo> entities) {
            mViewHolder.onNurseMessageCancel(entities);
        }

    }

    private class IOTEventListener implements IEventListener<P_IOTMessagePojo> {
        @Override
        public void onEventEnter(List<P_IOTMessagePojo> entities) {
            mViewHolder.onNewIOTMessageEnter(entities);
        }

        @Override
        public void onEventChanged(List<P_IOTMessagePojo> entities) {

        }

        @Override
        public void onEventCancel(List<P_IOTMessagePojo> entities) {
            mViewHolder.onIOTMessageCancel(entities);
        }

    }

    private class NotifyEventListener implements IEventListener<P_NotifyMessagePojo> {
        @Override
        public void onEventEnter(List<P_NotifyMessagePojo> entities) {
            mViewHolder.onNewNotifyMessageEnter(entities);
        }

        @Override
        public void onEventChanged(List<P_NotifyMessagePojo> entities) {
        }

        @Override
        public void onEventCancel(List<P_NotifyMessagePojo> entities) {
            mViewHolder.onNotifyMessageCancel(entities);

        }

    }

    private class SystemEventListener implements IEventListener<P_SystemMessagePojo> {
        @Override
        public void onEventEnter(List<P_SystemMessagePojo> entities) {
            mViewHolder.onNewSystemMessageEnter(entities);
        }

        @Override
        public void onEventChanged(List<P_SystemMessagePojo> entities) {

        }

        @Override
        public void onEventCancel(List<P_SystemMessagePojo> entities) {
            mViewHolder.onSystemMessageCancel(entities);
        }

    }

    private class ActivityCallback implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {

        }

        @Override
        public void onActivityStarted(Activity activity) {

        }

        @Override
        public void onActivityResumed(Activity activity) {
            mViewHolder.forwardTouchEvent(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            mViewHolder.forwardTouchEvent(null);
        }

        @Override
        public void onActivityStopped(Activity activity) {

        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

        }

        @Override
        public void onActivityDestroyed(Activity activity) {

        }
    }

}
