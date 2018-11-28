package com.cheerslife.lib_common.io.clouds;

import com.cheerslife.lib_common.io.clouds.patient.PatientRespone;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public interface IRestService {
    String path = "/api/visualCenter";

    /**
     * 获取当前科室的病人信息
     */
    @GET(path + "/Patient/FindPatientInfoByOffice")
    Call<PatientRespone.PatientsInfoRes> findAllPatientsInfo(@Query("OfficeID") String officeID);

    /**
     * 获取当前科室的所有的病人事件
     */
    @GET(path + "/Patient/FindPatientEventRecordByOffice")
    Call<PatientRespone.PatientEventRes> FindAllPatientsEvent(@Query("OfficeID") String officeID);


    /**
     * 获取当前科室病人的花费信息
     */
    @GET(path + "/Patient/QueryPatientSpend?officeid")
    Call<PatientRespone.PatientSpendRes> FindAllPatientsSpend(@Query("OfficeID") String officeID);

}
