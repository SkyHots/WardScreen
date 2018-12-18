package com.cheerslife.tv.pro_message.subscriber;

import android.util.Log;

import com.cheerslife.lib_common.rabbit.IDelegateSubscriber;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.tv.pro_message.pojos.PatientInfoPojo;
import com.cheerslife.utils.JsonUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.ENTER_HOSP;
import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.OTHER;
import static com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo.NurseMessageType.OUT_HOSP;
import static com.cheerslife.tv.pro_message.MessageState.ADDED;
import static com.cheerslife.tv.pro_message.MessageState.DELETED;
import static com.cheerslife.tv.pro_message.MessageState.MODIFIED;

public class PatientMessageSubscriber implements IDelegateSubscriber<List<PatientInfoPojo>> {
    private static final String TAG = "PatientMessageSubscribe";

    @Override
    public boolean isAvailable(String message) {
        try {
            JsonUtils.json2List(message, PatientInfoPojo.class);
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public void dispatch(List<PatientInfoPojo> entities) {
        if (entities == null || entities.isEmpty()) {
            Log.w(TAG, "dispatch: the message list is null");
            return;
        }
        for (PatientInfoPojo patientInfoPojo : entities) {
            if (patientInfoPojo == null) {
                Log.w(TAG, "dispatch: the patient info is null, continue");
                continue;
            }
            insertPatientMessage(patientInfoPojo);
        }
    }

    @Override
    public List<PatientInfoPojo> format(String message) {
        try {
            return JsonUtils.json2List(message, PatientInfoPojo.class);
        } catch (IOException e) {
            Log.w(TAG, "format: error, return empty list");
            return new ArrayList<>();
        }
    }

    private void insertPatientMessage(PatientInfoPojo patientInfoPojo) {
        P_NurseMessagePojo.Insert insert = new P_NurseMessagePojo.Insert();
        generateTypeAndTitle(patientInfoPojo, insert);
        insert.bedNo(patientInfoPojo.getBedNo());
        insert.content("");
        insert.insert();
    }

    private void generateTypeAndTitle(PatientInfoPojo patientInfoPojo, P_NurseMessagePojo.Insert insert) {
        String dataState = patientInfoPojo.getDataState();
        P_NurseMessagePojo.NurseMessageType type;
        String status = "";
        switch (dataState) {
            case ADDED:
                type = ENTER_HOSP;
                status = patientInfoPojo.getPatientState().equals("转入") ? "转入" : "入院";
                break;
            case MODIFIED:
                if (patientInfoPojo.getInHosState() == 1) {
                    type = OUT_HOSP;
                    status = patientInfoPojo.getPatientState().equals("转出") ? "转出" : "出院";
                } else {
                    type = OTHER;
                }
                break;
            case DELETED:
                type = OUT_HOSP;
                status = "转出";
                break;
            default:
                type = OTHER;
                break;
        }
        insert.type(type.type());
        insert.title(status + "患者" + patientInfoPojo.getBedNo() + "床");
    }
}
