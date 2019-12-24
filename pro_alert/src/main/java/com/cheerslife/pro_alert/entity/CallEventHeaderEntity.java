package com.cheerslife.pro_alert.entity;

import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public class CallEventHeaderEntity implements IJsonPojo, Serializable {
    @JsonProperty
    private String sender = "";
    @JsonProperty
    private int actionType;
    @JsonProperty
    private int messageType;

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public int getActionType() {
        return actionType;
    }

    public void setActionType(int actionType) {
        this.actionType = actionType;
    }

    public int getMessageType() {
        return messageType;
    }

    public void setMessageType(int messageType) {
        this.messageType = messageType;
    }

    @Override
    public String toString() {
        return "CallEventHeaderEntity{" +
                "sender='" + sender + '\'' +
                ", actionType=" + actionType +
                ", messageType=" + messageType +
                '}';
    }

    public CallEventHeaderEntity() {
    }

    public CallEventHeaderEntity(String sender, int actionType, int messageType) {
        this.sender = sender;
        this.actionType = actionType;
        this.messageType = messageType;
    }
}