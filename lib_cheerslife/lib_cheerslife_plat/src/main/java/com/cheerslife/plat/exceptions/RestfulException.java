package com.cheerslife.plat.exceptions;


import com.cheerslife.plat.pojos.ResultCodeManager;

/**
 * restful调用异常
 *
 * @author rent
 *
 */
@SuppressWarnings("serial")
 public class RestfulException extends PlatException {

    public RestfulException(String errorMsg) {
        super(ResultCodeManager.EC_RestfulError, errorMsg);
    }
}
