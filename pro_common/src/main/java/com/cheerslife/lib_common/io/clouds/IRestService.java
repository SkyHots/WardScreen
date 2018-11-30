package com.cheerslife.lib_common.io.clouds;

import com.cheerslife.lib_common.io.clouds.patient.PatientRespone;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public interface IRestService {
    String api_visualCenter = "/api/visualCenter";
    String api_iotCenter = "/api/centerManager";

    /**
     * 获取颜色配置信息
     */
    @GET(api_iotCenter + "/ColorConfig/FindColorConfigAll")
    Call<RCRespone.ConfigInfo> GetConfigInfo();


    /**
     * 获取所有的床位信息
     */
    @GET(api_visualCenter + "/ScreenBase/FindBedFileAll")
    Call<RCRespone.BedInfo> FindBedFileAll(@Query("OfficeID") String officeID);


    /**
     * 获取当前科室的病人信息
     */
    @GET(api_visualCenter + "/Patient/FindPatientInfoByOffice")
    Call<RCRespone.PatientsInfoRes> FindAllPatientsInfo(@Query("OfficeID") String officeID);

    /**
     * 获取当前科室的所有的病人事件
     */
    @GET(api_visualCenter + "/Patient/FindPatientEventRecordByOffice")
    Call<RCRespone.PatientEventRes> FindAllPatientsEvent(@Query("OfficeID") String officeID);


    /**
     * 获取当前科室病人的花费信息
     */
    @GET(api_visualCenter + "/Patient/QueryPatientSpend")
    Call<RCRespone.PatientSpendRes> FindAllPatientsSpend(@Query("OfficeID") String officeID);




}
