package com.cheerslife.plat.pojos.dictionary;

import com.cheerslife.LogLevel;
import com.cheerslife.plat.Plat;
import com.cheerslife.pojos.AbsPojo;
import com.cheerslife.utils.VLog;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class ServerOpt extends AbsPojo {

    private static final String DEFAULT_HOST = Plat.DEFAULT_HOST;
    private static final String DEFAULT_PORT = Plat.DEFAULT_PORT;

    /**
     * restful 服务器
     */
    @JsonProperty(defaultValue = DEFAULT_HOST)
    public String ecsHost = DEFAULT_HOST;

    /**
     * restful 服务端口
     */
    @JsonProperty(defaultValue = DEFAULT_PORT)
    public int ecsPort = Integer.parseInt(DEFAULT_PORT);


    public void set(String ecsHost, int ecsPort) {
        this.ecsHost = ecsHost;
        this.ecsPort = ecsPort;
    }

    public String getRestfulBaseUrl() {
        if (LogLevel.LOG2) {
            VLog.i(String.format("http://%s:%s", ecsHost, ecsPort));
        }
        return String.format("http://%s:%s", ecsHost, ecsPort);
    }
}

