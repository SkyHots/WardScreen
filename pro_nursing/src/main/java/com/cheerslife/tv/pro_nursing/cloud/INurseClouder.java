package com.cheerslife.tv.pro_nursing.cloud;


import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public interface INurseClouder {

    /**
     * 获取当前科室所有的护理项目信息
     */
    @GET("/NurseItem/FindNurseItem")
    Call<NurseRespone.NurseItemRes> findNurseItem(@Query("officeID") String officeID);

}
