package com.cheerslife.pojos;


import com.cheerslife.utils.JsonUtils;

/**
 * Created by rent on 15/7/7.
 */
abstract public class AbsPojo extends AbsObject implements IPojo {

    @Override
    public String toString() {
        try {
            return JsonUtils.pojo2Json(this);
        } catch (Exception e) {
            return super.toString();
        }
    }
}
