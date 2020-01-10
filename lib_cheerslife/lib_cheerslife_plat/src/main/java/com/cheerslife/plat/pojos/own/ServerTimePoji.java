package com.cheerslife.plat.pojos.own;

import com.cheerslife.pojos.IJsonPojo;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2020/01/10
 *     desc   :
 * </pre>
 */
public class ServerTimePoji implements IJsonPojo {

    @JsonProperty
    public long ServerTime;
    @JsonProperty
    public String DormancyConfig;

}
