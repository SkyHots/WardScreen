package com.cheerslife.plat;

import android.app.Application;

import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.api.ResourcesUtils;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class Plat {
    public static Application app;
    static private ServerOpt serverOpt = new ServerOpt();
    static public RestfulService restfulService;
    static public String OFFICEID="O000000008";

    static public void init(Application app) {
        ContextIniter.init(app);
        restfulService = RestfulService.getInstance();
        RestfulService.getInstance().setDefaultHost(
                serverOpt.getRestfulBaseUrl());
    }

}
