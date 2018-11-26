package com.cheerslife.lib_common.io.clouds.pojos;

import com.cheerslife.plat.pojos.ResultCodeManager;
import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class RCRespone implements IJsonPojo{
    @JsonProperty
    public Integer CODE;

    @JsonProperty
    public String MESSAGE;

    public boolean isSuccess() {
        return ResultCodeManager.isSuccessRC(CODE);
    }
}
