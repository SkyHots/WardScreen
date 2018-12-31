package com.cheerslife.pro_alert.eventobserver;

import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;

import java.util.List;

public interface ISystemEvent {
    void onNewSystemMessageEnter(List<P_SystemMessagePojo> messages);

    void onSystemMessageCancel(List<P_SystemMessagePojo> messages);
}
