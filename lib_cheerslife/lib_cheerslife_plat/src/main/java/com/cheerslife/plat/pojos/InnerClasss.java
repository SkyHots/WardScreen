package com.cheerslife.plat.pojos;

import android.content.Context;

import com.cheerslife.plat.interfaces.IRealmData;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * <pre>
 *     author : Administrator
 *     time   : 2019/08/15
 *     desc   :
 * </pre>
 */

@RealmClass
public class InnerClasss implements IRealmData, Serializable, Cloneable {

    @PrimaryKey
    private int UUID;


    @Override
    public int getUUID() {
        return 0;
    }

    @Override
    public RealmList getRealmList() {
        return null;
    }

    @Override
    public List getSubItems() {
        return null;
    }

    @Override
    public void init(Context cx, Object... params) {
        UUID = ((int) System.currentTimeMillis());
    }

    @Override
    public String toString() {
        return "InnerClasss{" +
                "UUID=" + UUID +
                '}';
    }
}
