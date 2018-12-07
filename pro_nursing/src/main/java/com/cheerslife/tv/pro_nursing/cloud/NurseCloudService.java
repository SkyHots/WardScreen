package com.cheerslife.tv.pro_nursing.cloud;

import com.cheerslife.plat.Plat;
import com.cheerslife.services.AbsService;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class NurseCloudService extends AbsService {
    static private INurseClouder iNurseClouder;

    static public INurseClouder getInstance() {
        return iNurseClouder;
    }

    static public INurseClouder initRestfulApi() {
        iNurseClouder = Plat.restfulService.createApi(INurseClouder.class);
        return iNurseClouder;
    }

}
