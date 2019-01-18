package com.cheerslife.plat.pojos.own.message;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.TimeUtils;

import io.realm.RealmObject;

public class P_SystemMessagePojo extends RealmObject {
    private static final String TAG = "P_SystemMessagePojo";

    private String title = "";
    private String content = "";
    private long time;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    public P_SystemMessagePojo() {
    }

    private P_SystemMessagePojo(Insert builder) {
        setTitle(builder.title);
        setContent(builder.content);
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

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public static final class Insert {
        private String title;
        private String content;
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

        public void insert() {
            P_SystemMessagePojo pojo = new P_SystemMessagePojo(this);
            Plat.getRealm().executeTransactionAsync(realm -> realm.insert(pojo));
        }
    }
}
