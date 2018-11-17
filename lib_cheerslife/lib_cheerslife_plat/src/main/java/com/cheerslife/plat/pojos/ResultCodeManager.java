package com.cheerslife.plat.pojos;

import com.cheerslife.plat.pojos.dictionary.ResultCode;
import com.cheerslife.pojos.mappojo.AbsPojoManagerWithMap;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public class ResultCodeManager extends AbsPojoManagerWithMap<ResultCode, Integer> {
    /**
     * 成功 200
     */
    static public final int EC_RC_Success = 200;
    /**
     * 请求参数错误 100
     */
    static public final int EC_RC_PARAMERROR = 100;

    static public final int EC_RC_INVALIDTOKEN = 502;


   /**
      * 未知错误异常
     */
    static public final int EC_NULLError = -100;

    /**
     * 通路异常
     */
    static public final int EC_ConnectError = -101;

    /**
     * 设备通讯异常
     */
    static public final int EC_DeviceIOError = -1022;


    /**
     * 云端访问异常
     */
    static public final int EC_RestfulError = -103;

    /**
     * 第三方登录已取消
     */
    static public final int EC_CancelAuth3rd = -104;

    static private ResultCodeManager instance = new ResultCodeManager();

    synchronized static public ResultCodeManager getInstance() {
        return instance;
    }

    private ResultCodeManager() {
    }

    static public boolean isSuccessRC(int rc) {
        return rc == EC_RC_Success;
    }

    public String getDescription(int code) {
        ResultCode rc = queryById(code);
        return rc == null ? null : rc.getName();
    }
}
