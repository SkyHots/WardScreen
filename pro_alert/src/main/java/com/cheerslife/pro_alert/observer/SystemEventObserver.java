package com.cheerslife.pro_alert.observer;

import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;

public class SystemEventObserver extends AbsObserver<P_SystemMessagePojo> {
    public SystemEventObserver(IEventListener<P_SystemMessagePojo> listener) {
        super(P_SystemMessagePojo.class, listener);
    }
}
