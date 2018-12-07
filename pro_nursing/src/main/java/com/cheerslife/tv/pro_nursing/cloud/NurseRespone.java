package com.cheerslife.tv.pro_nursing.cloud;

import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem123;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public interface NurseRespone {

    class NurseItemRes extends RCRespone {
        @JsonProperty
        public List<NurseItem123> DATA;
    }
}
