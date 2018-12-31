package com.cheerslife.pro_alert.eventobserver;

import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;

import java.util.List;

public interface INurseEvent {
    void onNewNurseMessageEnter(List<P_NurseMessagePojo> messages);

    void onNurseMessageCancel(List<P_NurseMessagePojo> messages);
}
