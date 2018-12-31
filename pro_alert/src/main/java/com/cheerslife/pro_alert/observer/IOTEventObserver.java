package com.cheerslife.pro_alert.observer;

import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;

public class IOTEventObserver extends AbsObserver<P_IOTMessagePojo> {
    public IOTEventObserver(IEventListener<P_IOTMessagePojo> listener) {
        super(P_IOTMessagePojo.class, listener);
    }
}
