package com.cheerslife.pro_alert.observer;

import android.util.Log;

import com.cheerslife.lib_message_observable.MessageRealmData;

import java.util.ArrayList;
import java.util.List;

import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;

public abstract class AbsObserver<T extends RealmObject> {
    private static final String TAG = "AbsObserver";
    private OrderedRealmCollectionChangeListener<RealmResults<T>> mChangeListener;
    private Class<T> mClazz;

    AbsObserver(Class<T> clazz, IEventListener<T> listener) {
        mClazz = clazz;
        observer(clazz, listener);
    }

    protected void observer(Class<T> clazz, IEventListener<T> listener) {
        RealmResults<T> messageResult = MessageRealmData.getInstance().getMessageResult(clazz);
        if (messageResult == null) {
            throw new RuntimeException();
        }
        mChangeListener = (pojos, changeSet) -> {
            Log.d(TAG, "observer: " + AbsObserver.this.getClass() + " data changed");
            if (changeSet.getState() == OrderedCollectionChangeSet.State.INITIAL) {
                return;
            }
            OrderedCollectionChangeSet.Range[] deletionRanges = changeSet.getDeletionRanges();
            List<T> deletionEntities = new ArrayList<>();
            for (OrderedCollectionChangeSet.Range deletionRange : deletionRanges) {
                for (int i = 0; i < deletionRange.length; i++) {
                    deletionEntities.add(messageResult.get(deletionRange.startIndex + i));
                }
            }
            if (listener != null && !deletionEntities.isEmpty()) {
                listener.onEventCancel(deletionEntities);
            }
            OrderedCollectionChangeSet.Range[] insertionRanges = changeSet.getInsertionRanges();
            List<T> insertEntities = new ArrayList<>();
            for (OrderedCollectionChangeSet.Range insertionRange : insertionRanges) {
                for (int i = 0; i < insertionRange.length; i++) {
                    insertEntities.add(messageResult.get(insertionRange.startIndex + i));
                }
            }
            if (listener != null && !insertEntities.isEmpty()) {
                listener.onEventEnter(insertEntities);
            }
        };
        messageResult.addChangeListener(mChangeListener);
    }

    public void unObserver() {
        RealmResults<T> messageResult = MessageRealmData.getInstance().getMessageResult(mClazz);
        if (messageResult == null) {
            throw new RuntimeException();
        }
        messageResult.removeChangeListener(mChangeListener);
    }
}
