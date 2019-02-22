package com.cheerslife.plat.pojos.own;

import android.content.Context;

import com.cheerslife.interfaces.Initialization;
import com.cheerslife.pojos.IJsonPojo;

import java.io.Serializable;

import io.realm.RealmModel;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * Author:rent
 * date:2019/2/18
 * des:
 */
@RealmClass
public class P_Wave implements RealmModel, Initialization, IJsonPojo, Serializable {

    @Override
    public void init(Context cx, Object... params) {

    }
    @PrimaryKey
    private int ID;
    private String name;
    private short age;

    public P_Wave() {
    }

    public P_Wave(String name, short age) {
        ID = this.hashCode();
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public short getAge() {
        return age;
    }

    public void setAge(short age) {
        this.age = age;
    }
}
