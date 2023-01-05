package com.cheerslife.pro_alert.subscriber;

import android.os.Handler;

import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.utils.third.EventUtils;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class CallEventSubscriber implements IDelegateSubscriber<CallEventEntity> {

    private static final String TAG = "CallEventSubscriber";
    private List<CallEventEntity> mCallEventEntities = new ArrayList<>();
    private Handler mHandler = new Handler();
    private ICallEventListener iCallEventListener;

    public void setCallEventListener(ICallEventListener callEventListener) {
        this.iCallEventListener = callEventListener;
    }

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

    @Override
    public void dispatch(CallEventEntity entities) {
        if (entities == null || iCallEventListener == null) {
            return;
        }
        CallEventHeaderEntity header = entities.getHeader();
        if (header != null) {
            if (isNormal(header)) {
                onNormalCallEvent(entities, header);
            } else if (isSOS(header)) {
                onSOSEvent(entities, header);
            }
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
        if (!Plat.PlatConfig.DOOR) {
            if (!isAutoHungUp && Plat.BEDNO.equals(entities.getBody().getBedNo()))
                EventUtils.postEvent(new Event.HungUpEvent());
        }
        if (mCallEventEntities.contains(entities)) {
            /*if (!Plat.PlatConfig.DOOR) {
                if (isAutoHungUp) {//20秒之后自动挂断的，不取消显示床头屏上的呼叫中弹框
                    return;
                }
            }*/
            if (!Plat.PlatConfig.DOOR) {
                if (!isAutoHungUp) {
                    mCallEventEntities.remove(entities);
                    iCallEventListener.onCallCancel(entities);
                }
            } else {
                mCallEventEntities.remove(entities);
                iCallEventListener.onCallCancel(entities);
            }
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

    //  2020/4/8 messageType 1呼叫  2通话中 3通话完成 4取消通话
    private boolean isCallCancel(CallEventHeaderEntity header) {
        int messageType = header.getMessageType();
        return messageType == 3 || messageType == 4;
    }

    private boolean isCallRinging(CallEventHeaderEntity header) {
        return header.getMessageType() == 1;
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
        CallEventBodyEntity body = entities.getBody();
        if (body == null || !body.getOfficeID().equals(Plat.OFFICEID) || !body.getWardID().equals(Plat.WARDID)) {
            return;
        }

        if (Plat.PlatConfig.DOOR) {
            EventUtils.postEvent(new Event.GreenLampEvent(true));
            if (mCallEventEntities.contains(entities)) {
                iCallEventListener.onCallRepeat(entities);
                updateCallType(entities);
            } else {
                mCallEventEntities.add(entities);
                iCallEventListener.onNewCallEnter(entities);
            }
        } else {
            if (body.getBedNo().equals(Plat.BEDNO)) {
                if (mCallEventEntities.contains(entities)) {
                    iCallEventListener.onCallRepeat(entities);
                    updateCallType(entities);
                } else {
                    mCallEventEntities.add(entities);
                    iCallEventListener.onNewCallEnter(entities);
                }
            }
        }
        // : 2020/6/1 自动取消呼叫显示 解决呼叫之后网络断开收不到mq消息导致呼叫一直显示的问题
        mHandler.removeCallbacksAndMessages(null);
        mHandler.postDelayed(() -> {
            isAutoHungUp = true;
            onCallCancel(entities);
            isAutoHungUp = false;
            if (Plat.PlatConfig.DOOR)
                EventUtils.postEvent(new Event.GreenLampEvent(false));
        }, 180000);
    }

    private boolean isAutoHungUp = false;

    private void updateCallType(CallEventEntity entities) {
        int index = mCallEventEntities.indexOf(entities);
        CallEventEntity callEventEntity = mCallEventEntities.get(index);
        if (callEventEntity.getBody().getCallHelpType() != entities.getBody().getCallHelpType()
                || callEventEntity.getHeader().getMessageType() != entities.getHeader().getMessageType()) {
            iCallEventListener.onCallTypeChanged(entities);
        }
    }

}
