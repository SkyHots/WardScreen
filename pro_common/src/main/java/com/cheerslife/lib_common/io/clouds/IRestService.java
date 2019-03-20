package com.cheerslife.lib_common.io.clouds;

import android.support.annotation.NonNull;

import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;

import io.reactivex.Observable;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Headers;
import retrofit2.http.PUT;
import retrofit2.http.Query;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public interface IRestService {
    String api_visualCenter = "/api/visualCenter";
    String api_iotCenter = "/api/iotCenter";
    String api_rescenter = "/api/resourceCenter";

    @PUT(api_visualCenter + "/ScreenBase/GetLargeScreenBaseConfig")
    Call<RCRespone.ServerTimeRes> GetLargeScreenBaseConfig(@Body RequestBody requestBody);

    /**
     * 获取已存在的科室名称
     */
    @GET(api_visualCenter + "/ScreenBase/FindOfficeAll")
    Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames();


    /**
     * 获取所欲病房科室
     */
    @GET(api_visualCenter + "/ScreenBase/FindWardByOfficeID")
    Call<RCRespone.WardNamesInfoRes> FindWardNames(@Query("OfficeID") String officeID);

    /**
     * 获取门口屏所需床位信息
     */
    @GET(api_iotCenter + "/DoorwayScreen/FindDoorwayScreenBedNoList")
    Call<RCRespone.DoorWayBedNoListInfoRes> FindDoorwayScreenBedNoList(@Query("officeID") String officeID,
                                                                       @Query("wardID") String wardID);


}
