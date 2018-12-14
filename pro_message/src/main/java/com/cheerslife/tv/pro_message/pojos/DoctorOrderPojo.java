package com.cheerslife.tv.pro_message.pojos;

import com.cheerslife.lib_common.adapter.MultiEntity;
import com.fasterxml.jackson.annotation.JsonProperty;

public class DoctorOrderPojo extends MultiEntity {
    @JsonProperty
    private String InhosId = "";
    @JsonProperty
    private int InhosTimes;

    public String getInhosId() {
        return InhosId;
    }

    public void setInhosId(String inhosId) {
        InhosId = inhosId;
    }

    public int getInhosTimes() {
        return InhosTimes;
    }

    public void setInhosTimes(int inhosTimes) {
        InhosTimes = inhosTimes;
    }
}
