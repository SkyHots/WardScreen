package com.cheerslife.plat.pojos.own.message;

import android.graphics.Color;
import android.util.Log;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.TimeUtils;

import io.realm.RealmObject;

public class P_NotifyMessagePojo extends RealmObject {
    private static final String TAG = "P_NotifyMessagePojo";

    private String title = "";
    private String content = "";
    private String from = "";
    private String color = "";
    private long time;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    public P_NotifyMessagePojo() {
    }

    private P_NotifyMessagePojo(Insert builder) {
        setTitle(builder.title);
        setContent(builder.content);
        setFrom(builder.from);
        setColor(builder.color);
        setTime(builder.time);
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

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public int getColor() {
        try {
            return Color.parseColor(color);
        } catch (Exception e) {
            Log.w(TAG, "getColor: the message color is wrong.");
            return Color.BLACK;
        }
    }

    public void setColor(String color) {
        this.color = color;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public static final class Insert {
        private String title;
        private String content;
        private String from;
        private String color;
        private long time = System.currentTimeMillis();

        public Insert() {
        }

        public Insert title(String val) {
            title = val;
            return this;
        }

        public Insert content(String val) {
            content = val;
            return this;
        }

        public Insert from(String val) {
            from = val;
            return this;
        }

        public Insert color(String val) {
            color = val;
            return this;
        }

        public void insert() {
            P_NotifyMessagePojo pojo = new P_NotifyMessagePojo(this);
            Plat.getRealm().executeTransactionAsync(realm -> realm.insert(pojo));
        }
    }
}
