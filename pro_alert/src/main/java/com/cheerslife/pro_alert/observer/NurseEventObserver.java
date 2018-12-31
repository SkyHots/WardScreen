package com.cheerslife.pro_alert.observer;

import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;

public class NurseEventObserver extends AbsObserver<P_NurseMessagePojo> {
    public NurseEventObserver(IEventListener<P_NurseMessagePojo> listener) {
        super(P_NurseMessagePojo.class, listener);
    }
}
