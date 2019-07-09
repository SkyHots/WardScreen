package com.cheerslife.utils.third;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.cheerslife.BuildConfig;
import com.google.common.eventbus.DeadEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class EventUtils {

    static final String TAG = "EventBus";
    static boolean ENABLE_LOG = false;

    static EventBus bus = new EventBus();

    static {
        bus.register(new DeadEventListener());
    }

    public static void regist(Object listener) {
        bus.register(listener);
    }

    public static void unregist(Object listener) {
        bus.unregister(listener);
    }

    public static boolean isRegisted(Object listener) {
        return bus.isRegistered(listener);
    }

    public static void postEvent(final Object event) {
        Handler h = new Handler(Looper.getMainLooper());
        h.post(new Runnable() {

            @Override
            public void run() {
                bus.post(event);
            }
        });

        h = null;

    }

    static public class DeadEventListener {

        @Subscribe
        public void listen(DeadEvent event) {

            if (BuildConfig.DEBUG && ENABLE_LOG) {
                Log.w(TAG,
                        String.format("###DeadEvent###\nevent:%s", event
                                .getEvent().getClass().getName()));
            }
        }
    }

}
