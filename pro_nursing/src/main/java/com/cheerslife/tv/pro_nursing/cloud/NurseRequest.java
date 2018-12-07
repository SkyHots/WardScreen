package com.cheerslife.tv.pro_nursing.cloud;

import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public interface NurseRequest {

    class NurseItemReq extends RCRequest {
        public NurseItemReq(String officeID) {
            super(officeID);
        }
    }
}
