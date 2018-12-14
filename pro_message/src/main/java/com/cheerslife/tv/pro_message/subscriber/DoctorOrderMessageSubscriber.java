package com.cheerslife.tv.pro_message.subscriber;

import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_message.pojos.DoctorOrderPojo;
import com.cheerslife.utils.JsonUtils;

import java.io.IOException;
import java.util.List;

import io.realm.RealmQuery;

import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.DOCTOR_ORDER;

public class DoctorOrderMessageSubscriber implements IDelegateSubscriber {
    private static final String TAG = "DoctorOrderMessageSubsc";

    public DoctorOrderMessageSubscriber() {
    }

    @Override
    public boolean isAvailable(String message) {
        try {
            JsonUtils.json2List(message, DoctorOrderPojo.class);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public void dispatch(String entities) {
        try {
            List<DoctorOrderPojo> list = JsonUtils.json2List(entities, DoctorOrderPojo.class);
            if (list == null || list.isEmpty()) {
                Log.w(TAG, "dispatch: the message list is null");
                return;
            }
            DoctorOrderPojo pojo = list.get(0);
            P_NurseMessagePojo messagePojo = new P_NurseMessagePojo();
            RealmQuery<P_Patient> realmQuery = Plat.getRealm().where(P_Patient.class)
                    .equalTo("InHosID", pojo.getInhosId())
                    .equalTo("InHosTimes", pojo.getInhosTimes());
            P_Patient patient = realmQuery.findFirst();
            if (patient == null) {
                Log.d(TAG, "dispatch: do not have this patient " + pojo.getInhosId());
                return;
            }
            messagePojo.setTitle(patient.getBedNO() + "床" + list.size() + "条新医嘱");
            messagePojo.setBedNo(patient.getBedNO());
            messagePojo.setTime(System.currentTimeMillis());
            messagePojo.setType(DOCTOR_ORDER.type());
            Plat.getRealm().executeTransaction(realm -> realm.insert(messagePojo));
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
