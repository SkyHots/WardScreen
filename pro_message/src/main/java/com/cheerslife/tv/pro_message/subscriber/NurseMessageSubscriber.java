package com.cheerslife.tv.pro_message.subscriber;

import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.tv.pro_message.pojos.NurseMessagePojo;
import com.cheerslife.utils.JsonUtils;

import java.util.List;

import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.NURSE;
import static com.cheerslife.tv.pro_message.MessageState.ADDED;
import static com.cheerslife.tv.pro_message.MessageState.DELETED;

public class NurseMessageSubscriber implements IDelegateSubscriber {
    private static final String TAG = "NurseMessageSubscriber";

    @Override
    public boolean isAvailable(String message) {
        try {
            JsonUtils.json2List(message, NurseMessagePojo.class);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public void dispatch(String entities) {
        try {
            List<NurseMessagePojo> list = JsonUtils.json2List(entities, NurseMessagePojo.class);
            if (list == null || list.isEmpty()) {
                Log.w(TAG, "dispatch: the message list is null");
                return;
            }
            for (NurseMessagePojo messagePojo : list) {
                if (messagePojo == null) {
                    Log.w(TAG, "dispatch: the nurse message is null, continue");
                    continue;
                }
                P_NurseMessagePojo.Insert insert = new P_NurseMessagePojo.Insert();
                insert.type(NURSE.type());
                switch (messagePojo.getDataState()) {
                    case ADDED:
                        insert.title(messagePojo.getItemContent());
                        insert.content(getMessageContent(messagePojo.getNurseItemDetailList()));
                        insert.insert();
                        break;
                    case DELETED:
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getMessageContent(List<NurseMessagePojo.NurseItemDetailListBean> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            NurseMessagePojo.NurseItemDetailListBean bean = list.get(i);
            sb.append(i + 1).append("、").append(bean.getDetailContent()).append("；");
        }
        int i = sb.lastIndexOf("；");
        sb.delete(i, i + 1);
        return sb.toString();
    }
}
