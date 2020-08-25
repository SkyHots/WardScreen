package com.cheerslife.pro_alert.subscriber;

import android.os.Handler;
import android.util.Log;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.utils.third.EventUtils;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class CallEventSubscriber implements IDelegateSubscriber<CallEventEntity> {
    private static final String TAG = "CallEventSubscriber";

    private List<CallEventEntity> mCurrentCalling = new ArrayList<>();
    private Handler mHandler = new Handler();

    public void setCallEventListener(ICallEventListener callEventListener) {
        this.iCallEventListener = callEventListener;
    }

    private ICallEventListener iCallEventListener;

    @Override
    public boolean isAvailable(String message) {
        try {
            new Gson().fromJson(message, CallEventEntity.class);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public CallEventEntity format(String message) {
        try {
            return new Gson().fromJson(message, CallEventEntity.class);
        } catch (Exception e) {
            return null;
        }
    }

    // TODO: 2020/3/11 这里接收不到推送过来的rabbit mq      呼叫机通过tcp协议给服务type（呼叫的类型1,2,3,4） 和DN CLDEMO_bed_01
    @Override
    public void dispatch(CallEventEntity entities) {
        Log.e(TAG, "dispatch: " + entities);
        if (entities == null) {
            Log.e(TAG, "dispatch: the CallEventEntity is null.");
            return;
        }
        if (iCallEventListener == null) {
            Log.e(TAG, "dispatch: the event listener is null");
            return;
        }
        CallEventHeaderEntity header = entities.getHeader();
        if (header == null) {
            Log.e(TAG, "dispatch: the header is null");
            return;
        }
        /*if (!isCallEvent(header)) {
            Log.e(TAG, "dispatch: this event is not a call event");
            return;
        }*/
        if (isNormal(header)) {
            onNormalCallEvent(entities, header);
        } else if (isSOS(header)) {
            onSOSEvent(entities, header);
        }

    }

    private boolean isSosCancel(CallEventHeaderEntity header) {
        return header.getMessageType() == 6;
    }

    private boolean isSosRinging(CallEventHeaderEntity header) {
        return header.getMessageType() == 5;
    }

    private void onSOSEvent(CallEventEntity entities, CallEventHeaderEntity header) {
        if (isSosRinging(header)) {
            onCallRinging(entities);
        } else if (isSosCancel(header)) {
            onCallCancel(entities);
        }
    }

    private void onCallCancel(CallEventEntity entities) {
        if (!Plat.PlatConfig.DOOR){
            EventUtils.postEvent(new Event.HungUpEvent());
        }
        if (mCurrentCalling.contains(entities)) {
            Log.e(TAG, "onCallCancel: ");
            mCurrentCalling.remove(entities);
            iCallEventListener.onCallCancel(entities);
        }
    }

    private boolean isSOS(CallEventHeaderEntity header) {
        return header.getMessageType() == 5
                || header.getMessageType() == 6;
    }

    private boolean isNormal(CallEventHeaderEntity header) {
        return header.getMessageType() == 1
                || header.getMessageType() == 2
                || header.getMessageType() == 3
                || header.getMessageType() == 4;
    }


    // TODO: 2020/4/8 messageType 1呼叫  2通话中 3通化完成 4取消通话
    private boolean isCallCancel(CallEventHeaderEntity header) {
        int messageType = header.getMessageType();
        return /*messageType == 2 ||*/ messageType == 3 || messageType == 4;
    }

    private boolean isCallRinging(CallEventHeaderEntity header) {
        return header.getMessageType() == 1;
    }

    private boolean isCallEvent(CallEventHeaderEntity header) {
        return header.getActionType() == 1;
    }

    private void onNormalCallEvent(CallEventEntity entities, CallEventHeaderEntity header) {
        if (isCallRinging(header)) {
            onCallRinging(entities);
        } else if (isCallCancel(header)) {
            onCallCancel(entities);
            EventUtils.postEvent(new Event.GreenLampEvent(false));
        }
    }

    private void onCallRinging(CallEventEntity entities) {
        if (entities.getBody() == null || !entities.getBody().getWardID().equals(Plat.WARDID) || !Plat.PlatConfig.DOOR) {
            return;
        }
        EventUtils.postEvent(new Event.GreenLampEvent(true));
        if (mCurrentCalling.contains(entities)) {
            Log.e(TAG, "onCallRepeat: ");
            iCallEventListener.onCallRepeat(entities);
            updateCallType(entities);
        } else {
            Log.e(TAG, "onNewCallEnter: ");
            mCurrentCalling.add(entities);
            iCallEventListener.onNewCallEnter(entities);
        }
        // TODO: 2020/6/1 自动取消呼叫显示 解决呼叫之后网络断开收不到mq消息导致呼叫一直显示的问题
        mHandler.removeCallbacksAndMessages(null);
        mHandler.postDelayed(() -> {
            onCallCancel(entities);
            EventUtils.postEvent(new Event.GreenLampEvent(false));
        }, 20000);
    }

    private void updateCallType(CallEventEntity entities) {
        int index = mCurrentCalling.indexOf(entities);
        CallEventEntity callEventEntity = mCurrentCalling.get(index);
        if (callEventEntity.getBody().getCallHelpType() != entities.getBody().getCallHelpType()
                || callEventEntity.getHeader().getMessageType() != entities.getHeader().getMessageType()) {
            iCallEventListener.onCallTypeChanged(entities);
        }
    }

}
