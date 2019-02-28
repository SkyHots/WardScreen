package com.cheerslife.tv.pro_message.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.lib_message_observable.MessageRealmData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.tv.pro_message.subscriber.DoctorOrderMessageSubscriber;
import com.cheerslife.tv.pro_message.subscriber.NurseMessageSubscriber;
import com.cheerslife.tv.pro_message.subscriber.PatientMessageSubscriber;

import org.jetbrains.annotations.TestOnly;

import io.realm.RealmResults;
import io.realm.Sort;

public class MessageViewModel extends AbsAndroidViewModel {
    private static final String TAG = "MessageViewModel";

    public static final int MAX_MESSAGE_LIST_SIZE = 500;

    private IDelegateSubscriber nurseMessageSubscriber = new NurseMessageSubscriber();
    private IDelegateSubscriber patientMessageSubscriber;
    private IDelegateSubscriber doctorOrderMessageSubscriber;


    public MessageViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
        SubscriberManager.getInstance().unsubscribe(nurseMessageSubscriber);
        SubscriberManager.getInstance().unsubscribe(patientMessageSubscriber);
        SubscriberManager.getInstance().unsubscribe(doctorOrderMessageSubscriber);
    }

    @Override
    public void init(Context cx, Object... params) {
        nurseMessageSubscriber = new NurseMessageSubscriber();
        patientMessageSubscriber = new PatientMessageSubscriber();
        doctorOrderMessageSubscriber = new DoctorOrderMessageSubscriber();
        SubscriberManager.getInstance().subscribe(doctorOrderMessageSubscriber);
        SubscriberManager.getInstance().subscribe(patientMessageSubscriber);
        SubscriberManager.getInstance().subscribe(nurseMessageSubscriber);


    }

    public AbsMutableLiveData<RealmResults<P_NurseMessagePojo>> nurseMessageData = new AbsMutableLiveData<RealmResults<P_NurseMessagePojo>>() {
        RealmResults<P_NurseMessagePojo> nurseMessagePojos;

        @Override
        protected void onActive() {
            super.onActive();
            nurseMessagePojos = MessageRealmData.getInstance().getNurseMessageResult().sort("time", Sort.DESCENDING);
//            RealmResults<P_NurseMessagePojo> nurseMessagePojos = Plat.getRealm().where(P_NurseMessagePojo.class).findAll().sort("time", Sort.DESCENDING);
            postValue(nurseMessagePojos);
            nurseMessagePojos.addChangeListener((pojos, changeSet) -> {
                Log.d(TAG, "onActive: " + pojos.size());
                if (pojos.size() <= MAX_MESSAGE_LIST_SIZE) {
                    Log.i(TAG, "onActive: needn't del data");
                    return;
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults<P_NurseMessagePojo> all = realm.where(P_NurseMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
                    for (int i = MAX_MESSAGE_LIST_SIZE; i < all.size(); i++) {
                        P_NurseMessagePojo pojo = all.get(i);
                        if (pojo != null) {
                            pojo.deleteFromRealm();
                        }
                    }
                }, () -> {
                    LogFile.saveLog(" 更新数据源 成功", false);
                }, error -> {
                    LogFile.saveLog(" 更新数据源 失败 " + error, false);
                });
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            nurseMessagePojos.removeAllChangeListeners();
        }
    };

    public MutableLiveData<RealmResults<P_IOTMessagePojo>> iotMessageData = new MutableLiveData<RealmResults<P_IOTMessagePojo>>() {
        RealmResults<P_IOTMessagePojo> messagePojos;

        @Override
        protected void onActive() {
            super.onActive();
// TODO: 2018/12/11 Test
            insertTestIOT();

            messagePojos = Plat.getRealm().where(P_IOTMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
            setValue(messagePojos);
            messagePojos.addChangeListener((pojos, changeSet) -> {
                if (pojos.size() <= MAX_MESSAGE_LIST_SIZE) {
                    Log.i(TAG, "onActive: needn't del data");
                    return;
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults<P_IOTMessagePojo> all = realm.where(P_IOTMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
                    for (int i = MAX_MESSAGE_LIST_SIZE; i < all.size(); i++) {
                        P_IOTMessagePojo pojo = all.get(i);
                        if (pojo != null) {
                            pojo.deleteFromRealm();
                        }
                    }
                }, () -> {
                    LogFile.saveLog(" 更新数据源 成功", false);
                }, error -> {
                    LogFile.saveLog(" 更新数据源 失败 " + error, false);
                });
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            messagePojos.removeAllChangeListeners();
        }
    };

    @TestOnly
    private void insertTestIOT() {
        P_IOTMessagePojo.Insert insert = new P_IOTMessagePojo.Insert();
        insert.bedNo("12")
                .icon("&#xe90e;")
                .title("12床设备损坏")
                .insert();
    }

    public MutableLiveData<RealmResults<P_NotifyMessagePojo>> notifyMessageData = new MutableLiveData<RealmResults<P_NotifyMessagePojo>>() {
        RealmResults<P_NotifyMessagePojo> messagePojos;

        @Override
        protected void onActive() {
            super.onActive();
            insertTestNotify();
            messagePojos = Plat.getRealm().where(P_NotifyMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
            setValue(messagePojos);
            messagePojos.addChangeListener((pojos, changeSet) -> {
                if (pojos.size() <= MAX_MESSAGE_LIST_SIZE) {
                    Log.i(TAG, "onActive: needn't del data");
                    return;
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults<P_NotifyMessagePojo> all = realm.where(P_NotifyMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
                    for (int i = MAX_MESSAGE_LIST_SIZE; i < all.size(); i++) {
                        P_NotifyMessagePojo pojo = all.get(i);
                        if (pojo != null) {
                            pojo.deleteFromRealm();
                        }
                    }
                }, () -> {
                    LogFile.saveLog(" 更新数据源 成功", false);
                }, error -> {
                    LogFile.saveLog(" 更新数据源 失败 " + error, false);
                });
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            messagePojos.removeAllChangeListeners();
        }
    };

    @TestOnly
    private void insertTestNotify() {
        P_NotifyMessagePojo.Insert insert = new P_NotifyMessagePojo.Insert();
        insert.color("#E89E6B").content("DFeds").from("护士长").title("测试").insert();
    }

    public MutableLiveData<RealmResults<P_SystemMessagePojo>> systemMessageData = new MutableLiveData<RealmResults<P_SystemMessagePojo>>() {
        RealmResults<P_SystemMessagePojo> messagePojos;

        @Override
        protected void onActive() {
            super.onActive();

            messagePojos = Plat.getRealm().where(P_SystemMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
            setValue(messagePojos);
            messagePojos.addChangeListener((pojos, changeSet) -> {
                postValue(messagePojos);
                if (pojos.size() <= MAX_MESSAGE_LIST_SIZE) {
                    Log.i(TAG, "onActive: needn't del data");
                    return;
                }
                Plat.getRealm().executeTransactionAsync(realm -> {
                    RealmResults<P_SystemMessagePojo> all = realm.where(P_SystemMessagePojo.class).equalTo("isNew", true).findAll().sort("time", Sort.DESCENDING);
                    for (int i = MAX_MESSAGE_LIST_SIZE; i < all.size(); i++) {
                        P_SystemMessagePojo pojo = all.get(i);
                        if (pojo != null) {
                            pojo.deleteFromRealm();
                        }
                    }
                }, () -> {
                    LogFile.saveLog(" 更新数据源 成功", false);
                }, error -> {
                    LogFile.saveLog(" 更新数据源 失败 " + error, false);
                });
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            messagePojos.removeAllChangeListeners();
        }
    };

    @TestOnly
    private void insertTestSystem() {
        P_SystemMessagePojo.Insert insert = new P_SystemMessagePojo.Insert();
        insert.content("DFeds").title("测试").insert();
    }

}
