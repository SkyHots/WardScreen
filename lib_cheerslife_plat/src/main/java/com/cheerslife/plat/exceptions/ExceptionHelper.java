package com.cheerslife.plat.exceptions;


import com.cheerslife.plat.pojos.ResultCodeManager;

/**
 * Created by rent .
 */
public class ExceptionHelper {
    static public Exception newPlatException(int errorCode) {
        return new PlatException(errorCode);
    }

    static public Exception newConnectException() {
        return new PlatException(ResultCodeManager.EC_ConnectError);
    }


    static public Exception newRestfulException(String errorInfo) {
        return new RestfulException(errorInfo);
    }

    static public Exception newRCException(int rcCode) {
        return new RCException(rcCode);
    }

    static public Exception newRestfulNullException() {
        return new RestfulException("restful调用返回空值");
    }
}
