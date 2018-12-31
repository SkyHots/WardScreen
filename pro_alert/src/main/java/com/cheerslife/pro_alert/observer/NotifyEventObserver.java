package com.cheerslife.pro_alert.observer;

import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;

public class NotifyEventObserver extends AbsObserver<P_NotifyMessagePojo> {
    public NotifyEventObserver(IEventListener<P_NotifyMessagePojo> listener) {
        super(P_NotifyMessagePojo.class, listener);
    }
}
