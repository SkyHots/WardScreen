package com.cheerslife.plat.exceptions;

/**
 * RC码异常
 *
 * @author rent
 */
@SuppressWarnings("serial")
public class RCException extends PlatException {

    public RCException(int errorCode) {
        super(errorCode);
    }

}
