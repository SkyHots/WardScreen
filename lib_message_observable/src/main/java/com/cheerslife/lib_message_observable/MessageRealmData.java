package com.cheerslife.lib_message_observable;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;

import io.realm.RealmResults;

public class MessageRealmData {
    private MessageRealmData() {
    }

    private RealmResults<P_NurseMessagePojo> mNurseMessageResult;
    private RealmResults<P_IOTMessagePojo> mIOTMessageResult;
    private RealmResults<P_NotifyMessagePojo> mNotifyMessageResult;
    private RealmResults<P_SystemMessagePojo> mSystemMessageResult;

    public static MessageRealmData getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final MessageRealmData INSTANCE = new MessageRealmData();
    }

    public RealmResults<P_NurseMessagePojo> getNurseMessageResult() {
        if (mNurseMessageResult == null) {
            mNurseMessageResult = Plat.getRealm().where(P_NurseMessagePojo.class).equalTo("isNew",true).findAllAsync();
        }
        return mNurseMessageResult;
    }

    public RealmResults<P_IOTMessagePojo> getIOTMessageResult() {
        if (mIOTMessageResult == null) {
            mIOTMessageResult = Plat.getRealm().where(P_IOTMessagePojo.class).equalTo("isNew",true).findAllAsync();
        }
        return mIOTMessageResult;
    }

    public RealmResults<P_NotifyMessagePojo> getNotifyMessageResult() {
        if (mNotifyMessageResult == null) {
            mNotifyMessageResult = Plat.getRealm().where(P_NotifyMessagePojo.class).equalTo("isNew",true).findAllAsync();
        }
        return mNotifyMessageResult;
    }

    public RealmResults<P_SystemMessagePojo> getSystemMessageResult() {
        if (mSystemMessageResult == null) {
            mSystemMessageResult = Plat.getRealm().where(P_SystemMessagePojo.class).equalTo("isNew",true).findAllAsync();
        }
        return mSystemMessageResult;
    }

    @SuppressWarnings("unchecked")
    public <T> RealmResults<T> getMessageResult(Class<T> clazz) {
        if (clazz == P_NurseMessagePojo.class) {
            return (RealmResults<T>) getNurseMessageResult();
        } else if (clazz == P_IOTMessagePojo.class) {
            return (RealmResults<T>) getIOTMessageResult();
        } else if (clazz == P_NotifyMessagePojo.class) {
            return (RealmResults<T>) getNotifyMessageResult();
        } else if (clazz == P_SystemMessagePojo.class) {
            return (RealmResults<T>) getSystemMessageResult();
        }
        return null;
    }

}
