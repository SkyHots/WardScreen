package com.cheerslife.pro_alert.eventobserver;

import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;

import java.util.List;

public interface INotifyEvent {
    void onNewNotifyMessageEnter(List<P_NotifyMessagePojo> messages);

    void onNotifyMessageCancel(List<P_NotifyMessagePojo> messages);
}
