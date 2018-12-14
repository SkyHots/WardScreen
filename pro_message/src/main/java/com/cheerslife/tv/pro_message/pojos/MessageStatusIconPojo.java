package com.cheerslife.tv.pro_message.pojos;

import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;

import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.DOCTOR_ORDER;
import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.ENTER_HOSP;
import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.OTHER;
import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.OUT_HOSP;

public class MessageStatusIconPojo {
    private int iconColor;
    private String iconText = "";

    public MessageStatusIconPojo(int iconColor, String iconText) {
        this.iconColor = iconColor;
        this.iconText = iconText;
    }

    public int getIconColor() {
        return iconColor;
    }

    public String getIconText() {
        return iconText;
    }

    public static MessageStatusIconPojo getIconStatus(P_NurseMessagePojo.NurseMessageType type) {
        switch (type) {
            case OUT_HOSP:
                return new MessageStatusIconPojo(OUT_HOSP.getColor(), OUT_HOSP.getText());
            case ENTER_HOSP:
                return new MessageStatusIconPojo(ENTER_HOSP.getColor(), ENTER_HOSP.getText());
            case DOCTOR_ORDER:
                return new MessageStatusIconPojo(DOCTOR_ORDER.getColor(), DOCTOR_ORDER.getText());
            default:
                return new MessageStatusIconPojo(OTHER.getColor(), OTHER.getText());
        }
    }
}
