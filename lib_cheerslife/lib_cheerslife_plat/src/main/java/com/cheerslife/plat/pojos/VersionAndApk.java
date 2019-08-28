package com.cheerslife.plat.pojos;

import android.content.Context;

import com.cheerslife.plat.interfaces.IRealmData;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.List;

import io.realm.RealmList;
import io.realm.annotations.PrimaryKey;
import io.realm.annotations.RealmClass;

/**
 * <pre>
 *     author : Administrator
 *     time   : 2019/08/14
 *     desc   :
 * </pre>
 */
@RealmClass
public class VersionAndApk implements IRealmData, Serializable, Cloneable {

    @PrimaryKey
    private int UUID;
    @JsonProperty("showapi_res_error")
    private String resError;
    @JsonProperty("showapi_res_id")
    private String resId;
    @JsonProperty("showapi_res_code")
    private int resCode;
    @JsonProperty("showapi_res_body")
    private InnerClasss resBody;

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

    public void setUUID(int UUID) {
        this.UUID = UUID;
    }

    public String getResError() {
        return resError;
    }

    public void setResError(String resError) {
        this.resError = resError;
    }

    public String getResId() {
        return resId;
    }

    public void setResId(String resId) {
        this.resId = resId;
    }

    public int getResCode() {
        return resCode;
    }

    public void setResCode(int resCode) {
        this.resCode = resCode;
    }

    public InnerClasss getResBody() {
        return resBody;
    }

    public void setResBody(InnerClasss resBody) {
        this.resBody = resBody;
    }

    @Override
    public String toString() {
        return "VersionAndApk{" +
                "UUID=" + UUID +
                ", resError='" + resError + '\'' +
                ", resId='" + resId + '\'' +
                ", resCode=" + resCode +
                ", resBody=" + resBody +
                '}';
    }
}
