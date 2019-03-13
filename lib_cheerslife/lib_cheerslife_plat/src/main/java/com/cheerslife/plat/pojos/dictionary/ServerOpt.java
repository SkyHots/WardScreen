package com.cheerslife.plat.pojos.dictionary;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.AbsPojo;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class ServerOpt extends AbsPojo {

    private static final String DEFAULT_HOST = "192.168.2.221";
    private static final String DEFAULT_PORT = "900";

    /**
     * restful 服务器
     */
    @JsonProperty(defaultValue = DEFAULT_HOST)
    public static String ecsHost = DEFAULT_HOST;

    /**
     * restful 服务端口
     */
    @JsonProperty(defaultValue = DEFAULT_PORT)
    public static int ecsPort = Integer.parseInt(DEFAULT_PORT);


    public static void set(String ecsHost, int ecsPort) {
        if (StringUtils.isNotBlank(ecsHost))
            ServerOpt.ecsHost = ecsHost;
        if (ecsPort != 0)
            ServerOpt.ecsPort = ecsPort;
    }

    public static void set(String ecsHost) {
        if (StringUtils.isNotBlank(ecsHost))
            ServerOpt.ecsHost = ecsHost;
        ServerOpt.ecsPort = Integer.parseInt(DEFAULT_PORT);
    }

    public static String getRestfulBaseUrl() {
        if (LogLevel.LOG2) {
            VLog.i(Plat.BuildConfig.INIT_TAG, String.format("http://%s:%s", ecsHost, ecsPort));
        }
        return String.format("http://%s:%s", ecsHost, ecsPort);
    }
}

