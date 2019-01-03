package com.cheerslife.tv.pro_nursing.pojos.own;

import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.place.P_Bed;

import java.util.List;

import io.realm.RealmResults;

/**
 * Author:rent
 * date:2018/12/10
 * des:
 */
public class ExchangeBed implements Cloneable {
    public P_BedExchange bedExchange;
    public P_Bed oldBed;
    public P_Bed newBed;

    @Override
    public ExchangeBed clone() throws CloneNotSupportedException {
        oldBed = (P_Bed) oldBed.clone();
        newBed = (P_Bed) newBed.clone();
        bedExchange = (P_BedExchange) bedExchange.clone();
        return this;
    }


}
