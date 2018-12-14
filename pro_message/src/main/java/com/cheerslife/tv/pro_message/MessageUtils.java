package com.cheerslife.tv.pro_message;

import com.cheerslife.tv.pro_message.pojos.NurseMessagePojo;

import java.util.List;

public class MessageUtils {
    public static String getNurseMessageContent(List<NurseMessagePojo.NurseItemDetailListBean> detailList) {
        if (detailList == null || detailList.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < detailList.size(); i++) {
            NurseMessagePojo.NurseItemDetailListBean bean = detailList.get(i);
            builder.append(i).append("、").append(bean.getDetailContent());
            if (i != detailList.size() - 1) {
                builder.append(";");
            }
        }
        return builder.toString();
    }
}
