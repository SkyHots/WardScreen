package com.cheerslife.plat.pojos.own.message;

import android.graphics.Color;
import android.util.Log;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.TimeUtils;

import io.realm.RealmObject;
import io.realm.annotations.Required;

public class P_NurseMessagePojo extends RealmObject {
    private static final int ENTER_HOSP = 0;
    private static final int OUT_HOSP = 1;
    private static final int DOCTOR_ORDER = 2;
    private static final int NURSE = 3;
    public static final int ALARM = 4;
    private static final int OTHER = -1;
    private static final String TAG = "P_NurseMessagePojo";
    private int type;
    @Required
    private String title = "";
    private String content = "";
    private String bedNo = "";

    private long time;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    public P_NurseMessagePojo() {
    }
    private P_NurseMessagePojo(Insert builder) {
        setType(builder.type);
        setTitle(builder.title);
        setContent(builder.content);
        setTime(builder.time);
        setBedNo(builder.bedNo);
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public NurseMessageType getType() {
        switch (type) {
            case ENTER_HOSP:
                return NurseMessageType.ENTER_HOSP;
            case OUT_HOSP:
                return NurseMessageType.OUT_HOSP;
            case DOCTOR_ORDER:
                return NurseMessageType.DOCTOR_ORDER;
            case NURSE:
                return NurseMessageType.NURSE;
            case ALARM:
                return NurseMessageType.ALARM;
            default:
                return NurseMessageType.OUT_HOSP;
        }
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }


    public static final class Insert {
        private int type;
        private String title = "";
        private String content = "";
        private long time;
        private String bedNo = "";

        public Insert() {
            time = System.currentTimeMillis();
        }

        public Insert type(int val) {
            type = val;
            return this;
        }

        public Insert title(String val) {
            title = val;
            return this;
        }

        public Insert content(String val) {
            content = val;
            return this;
        }

        public Insert bedNo(String bedNo) {
            this.bedNo = bedNo;
            return this;
        }

        public void insert() {
            P_NurseMessagePojo messagePojo = new P_NurseMessagePojo(this);
            if (messagePojo.getType() == NurseMessageType.OTHER) {
                Log.w(TAG, "insert: message type is other, do not insert");
                return;
            }
            Plat.getRealm().executeTransactionAsync(realm -> realm.insert(messagePojo)
                    , () -> {
                        Log.e(TAG, "insert: message success " + messagePojo);
                    }, error -> {
                        Log.e(TAG, "insert: message fail " + messagePojo);
                    });
        }
    }

    public enum NurseMessageType {

        ENTER_HOSP(P_NurseMessagePojo.ENTER_HOSP, "#0086CD", "入"),
        OUT_HOSP(P_NurseMessagePojo.OUT_HOSP, "#26AE60", "出"),
        DOCTOR_ORDER(P_NurseMessagePojo.DOCTOR_ORDER, "#E67E23", "嘱"),
        NURSE(P_NurseMessagePojo.NURSE, "#E67E23", "护"),
        ALARM(P_NurseMessagePojo.ALARM, "#E84C3C", "&#xe9a8;"),
        OTHER(P_NurseMessagePojo.OTHER, "#ffffff", "他");

        private int type;
        private String color;
        private String text;

        NurseMessageType(int type, String color, String text) {
            this.type = type;
            this.color = color;
            this.text = text;
        }

        public int type() {
            return type;
        }

        public int getColor() {
            try {
                return Color.parseColor(color);
            } catch (Exception e) {
                Log.w(TAG, "getColor: the message color is wrong");
                return Color.BLACK;
            }
        }

        public String getText() {
            return text;
        }
    }

}
