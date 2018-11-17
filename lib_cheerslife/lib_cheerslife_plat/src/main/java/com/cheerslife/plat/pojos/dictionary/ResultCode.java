package com.cheerslife.plat.pojos.dictionary;

import com.cheerslife.pojos.AbsKeyPojo;
import com.cheerslife.utils.api.ResourcesUtils;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Created by rent on 15/6/3.
 */
public class ResultCode extends AbsKeyPojo<Integer> {

    @JsonProperty
    protected int id;

    @JsonProperty
    protected String name;

    @Override
    public Integer getID() {
        return id;
    }

    @Override
    public String getName() {
        return ResourcesUtils.getStringOrFromRes(name);
    }
}
