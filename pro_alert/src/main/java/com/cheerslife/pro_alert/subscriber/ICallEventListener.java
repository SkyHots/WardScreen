package com.cheerslife.pro_alert.subscriber;

import com.cheerslife.pro_alert.entity.CallEventEntity;

public interface ICallEventListener {
    void onNewCallEnter(CallEventEntity event);

    void onCallRepeat(CallEventEntity event);

    void onCallCancel(CallEventEntity event);

    void onCallTypeChanged(CallEventEntity event);
}
