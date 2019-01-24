package com.cheerslife.tv.pro_message.subscriber;

import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.tv.pro_message.pojos.DoctorOrderPojo;
import com.cheerslife.utils.JsonUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import io.realm.RealmQuery;

import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.DOCTOR_ORDER;

public class DoctorOrderMessageSubscriber implements IDelegateSubscriber<List<DoctorOrderPojo>> {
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
    public void dispatch(List<DoctorOrderPojo> entities) {
        if (entities == null || entities.isEmpty()) {
            Log.w(TAG, "dispatch: the message list is null");
            return;
        }
        DoctorOrderPojo pojo = entities.get(0);
        P_NurseMessagePojo messagePojo = new P_NurseMessagePojo();
        RealmQuery<P_Patient> realmQuery = Plat.getRealm().where(P_Patient.class)
                .equalTo("InHosID", pojo.getInhosId())
                .equalTo("InHosTimes", pojo.getInhosTimes()).equalTo("isNew", true);
        P_Patient patient = realmQuery.findFirst();
        if (patient == null) {
            Log.d(TAG, "dispatch: do not have this patient " + pojo.getInhosId());
            return;
        }
        messagePojo.setTitle(patient.getBedNO() + "床" + entities.size() + "条新医嘱");
        messagePojo.setBedNo(patient.getBedNO());
        messagePojo.setTime(System.currentTimeMillis());
        messagePojo.setType(DOCTOR_ORDER.type());
        Plat.getRealm().executeTransactionAsync(realm -> realm.insert(messagePojo), () -> {
            LogFile.saveLog(" 更新数据源 成功 ",false);
        }, error -> {
            LogFile.saveLog(" 更新数据源 失败 "+error,false);
        });
    }

    @Override
    public List<DoctorOrderPojo> format(String message) {
        try {
            return JsonUtils.json2List(message, DoctorOrderPojo.class);
        } catch (IOException e) {
            Log.w(TAG, "format: error, return empty list");
            return new ArrayList<>();
        }
    }
}
