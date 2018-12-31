package com.cheerslife.pro_alert.eventobserver;

import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;

import java.util.List;

public interface IIOTEvent {
    void onNewIOTMessageEnter(List<P_IOTMessagePojo> messages);

    void onIOTMessageCancel(List<P_IOTMessagePojo> messages);
}
