package com.cheerslife.pro_alert.entity;

import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.Gson;

import java.io.Serializable;
import java.util.Objects;

public class CallEventEntity implements IJsonPojo, Serializable {
    @JsonProperty
    private CallEventHeaderEntity header = new CallEventHeaderEntity();
    @JsonProperty
    private String body = "";

    public CallEventHeaderEntity getHeader() {
        return header;
    }

    public void setHeader(CallEventHeaderEntity header) {
        this.header = header;
    }

    private CallEventBodyEntity bodyEntity;

    public CallEventBodyEntity getBody() {
        if (bodyEntity != null)
            return bodyEntity;
        try {
            bodyEntity = new Gson().fromJson(body, CallEventBodyEntity.class);
            //下面的fastjackson有问题
//            bodyEntity = JsonUtils.json2Pojo(body, CallEventBodyEntity.class);
        } catch (Exception e) {
            return null;
         }
        return bodyEntity;
    }

    public void setBody(CallEventBodyEntity body) {
        try {
            this.body = JsonUtils.pojo2Json(body);
        } catch (Exception e) {
            this.body = "";
        }
    }

    public void setBodyNull() {
        this.bodyEntity = null;
    }

    @Override
    public String toString() {
        return "WrapperEntity{" +
                "header=" + header +
                ", body='" + body + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CallEventEntity that = (CallEventEntity) o;
        return Objects.equals(getBody(), that.getBody());
    }

    @Override
    public int hashCode() {

        return Objects.hash(body);
    }
}
