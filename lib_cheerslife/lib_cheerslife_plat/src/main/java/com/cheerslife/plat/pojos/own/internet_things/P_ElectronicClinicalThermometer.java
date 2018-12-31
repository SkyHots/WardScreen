package com.cheerslife.plat.pojos.own.internet_things;

import android.text.TextUtils;

import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.api.TimeUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.realm.RealmObject;

public class P_ElectronicClinicalThermometer extends RealmObject implements IJsonPojo {

    /**
     * LotDeviceTypeName : 多体征采集仪
     * ShowIcon : 
     * BatteryPercentage : 12
     * Message : 血压110.87 mmgH  呼吸 18次/分
     */
    boolean isNew = true;
    long object = TimeUtils.getNowTime();
    @JsonProperty
    private String LotDeviceTypeName = "";
    @JsonProperty
    private String ShowIcon = "";
    @JsonProperty
    private int BatteryPercentage;
    @JsonProperty
    private String Message = "";
    @JsonProperty
    private long RecordTime;

    public String getLotDeviceTypeName() {
        return LotDeviceTypeName;
    }

    public void setLotDeviceTypeName(String LotDeviceTypeName) {
        this.LotDeviceTypeName = LotDeviceTypeName;
    }

    public String getShowIcon() {
        return ShowIcon;
    }

    public void setShowIcon(String ShowIcon) {
        this.ShowIcon = ShowIcon;
    }

    public int getBatteryPercentage() {
        return BatteryPercentage;
    }

    public void setBatteryPercentage(int BatteryPercentage) {
        this.BatteryPercentage = BatteryPercentage;
    }

    public String getMessage() {
        return TextUtils.isEmpty(Message) ? "" : Message.replace("|", "\n");
    }

    public void setMessage(String Message) {
        this.Message = Message;
    }

    public long getRecordTime() {
        return RecordTime;
    }

    public void setRecordTime(long recordTime) {
        RecordTime = recordTime;
    }
}
