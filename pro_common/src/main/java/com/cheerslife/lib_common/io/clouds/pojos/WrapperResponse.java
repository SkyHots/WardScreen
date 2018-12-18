package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.plat.pojos.ResultCodeManager;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WrapperResponse<T> extends RCRespone implements IJsonPojo {
    @JsonProperty
    public int CODE;

    @JsonProperty
    public String MESSAGE;

    public boolean isSuccess() {
        return ResultCodeManager.isSuccessRC(CODE);
    }

    @JsonProperty
    public T DATA;

}
