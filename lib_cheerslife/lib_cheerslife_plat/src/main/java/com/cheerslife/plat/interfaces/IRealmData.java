package com.cheerslife.plat.interfaces;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.util.List;

import io.realm.RealmList;
import io.realm.RealmModel;

/**
 * Author:rent
 * date:2019/6/18
 * des:
 */
public interface IRealmData<E> extends Initialization, RealmModel, IJsonPojo {
    int getUUID();

    RealmList<E> getRealmList();

    List<E> getSubItems();
}
