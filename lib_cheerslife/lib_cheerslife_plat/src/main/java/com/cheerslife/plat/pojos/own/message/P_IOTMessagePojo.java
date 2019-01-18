package com.cheerslife.plat.pojos.own.message;

import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.TimeUtils;

import io.realm.RealmObject;
import io.realm.annotations.Required;

public class P_IOTMessagePojo extends RealmObject {
    private static final String TAG = "P_IOTMessagePojo";
    @Required
    private String title = "";
    private String bedNo = "";
    private String icon = "";
    private long time;
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    public P_IOTMessagePojo() {
    }

    private P_IOTMessagePojo(Insert insert) {
        setTitle(insert.title);
        setBedNo(insert.bedNo);
        setIcon(insert.icon);
        setTime(insert.time);
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }


    public static final class Insert {
        private String title;
        private String bedNo;
        private String icon;
        private long time = System.currentTimeMillis();

        public Insert() {
        }

        public Insert title(String val) {
            title = val;
            return this;
        }

        public Insert bedNo(String val) {
            bedNo = val;
            return this;
        }

        public Insert icon(String val) {
            icon = val;
            return this;
        }

        public Insert time(long val) {
            time = val;
            return this;
        }

        public void insert() {
            P_IOTMessagePojo pojo = new P_IOTMessagePojo(this);
            Plat.getRealm().executeTransactionAsync(realm -> realm.insert(pojo));
        }
    }
}
