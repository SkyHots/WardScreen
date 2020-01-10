package com.cheerslife.lib_common.io.clouds;

import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.pojos.VersionAndApk;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Query;
import retrofit2.http.Url;

/**
 * Author:rent
 * date:2018/11/27
 * des:
 */
public interface IRestService {
    String api_visualCenter = "/api/visualCenter";
    String api_iotCenter = "/api/iotCenter";
    String api_centerManage = "/api/centerManager";

    @GET(api_iotCenter + "/Screen/GetServerTime")
    Call<RCRespone.ServerTime> GetServerTime();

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

    /**
     * 获取颜色配置信息
     */
    @GET(api_centerManage + "/ColorConfig/FindColorConfigAll")
    Call<RCRespone.ConfigInfoRes> GetConfigInfo();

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
     * 科室病人等配置信息
     */
    @GET(api_visualCenter + "/Nurse/FindOffice_ConfigByOfficeID")
    Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(@Query("OfficeId") String officeID);

    /**
     * 获取简介地址
     */
    @GET(api_iotCenter + "/Screen/GetDisplayUrl")
    Call<RCRespone.GetIntroInfoRes> GetDisplayUrl(@Query("screenType") String screenType,
                                                  @Query("displayType") String displayType);

    /**
     * 获取院内导航
     */
    @GET(api_iotCenter + "/DoorwayScreen/GetOfficeNavigation")
    Call<RCRespone.GetOfficeNavigationRes> GetOfficeNavigation(@Query("officeid") String officeid);

    @GET(api_iotCenter + "/Screen/GetScreenInfoByCode")
    Call<RCRespone.GetScreenMQ> getIsRegist2(@Query("screenCode") String paramString);

    // TODO: 2019/10/25 显示护士医生的工作照缺少baseUrl
    @GET(api_iotCenter + "/BedheadScreen/GetBedInfo")
    Call<RCRespone.DoorWayBedNoInfoRes> GetBedInfo(@Query("officeID") String officeID,
                                                   @Query("hisBedNo") String hisBedNo);

    @GET(api_iotCenter + "/BedheadScreen/GetPatientMatters")
    Call<RCRespone.BedMatterListInfoRes> GetPatientMatters(@Query("officeID") String officeID,
                                                           @Query("inHosID") String inHosID, @Query("inHosTimes") int inHosTimes);

    @GET(api_iotCenter + "/BedheadScreen/GetPatientStatus")
    Call<RCRespone.PatientStateRespone> GetPatientStatus(@Query("officeID") String officeID,
                                                         @Query("inHosID") String inHosID, @Query("inHosTimes") int inHosTimes);

    @POST(api_iotCenter + "/BedheadScreen/AddOrUpdatePatientStatus")
    Call<RCRespone.UpdatePatientStateRespone> AddOrUpdatePatientStatus(@Body RCRequest.PatientStatusData task);

    //获取病人总花费
    @GET(api_iotCenter + "/BedheadScreen/GetPatientSpendVM")
    Call<RCRespone.PatientCostRespone> GetPatientSpendVM(@Query("inHosID") String inHosID, @Query("inHosTimes") int inHosTimes);

    //获取病人日花费
    @GET(api_iotCenter + "/BedheadScreen/GetPatientOneDayDetailList")
    Call<RCRespone.PatientDayListingRespone> GetPatientOneDayDetailList(@Query("officeID") String officeID,
                                                                        @Query("inHosID") String inHosID,
                                                                        @Query("inHosTimes") int inHosTimes,
                                                                        @Query("date") String date);

    //获取患者任务
    @GET(api_iotCenter + "/BedheadScreen/GetPatientTaskList")
    Call<RCRespone.PatientTaskListRespone> GetPatientTaskList(@Query("officeID") String officeID,
                                                              @Query("inHosID") String inHosID,
                                                              @Query("inHosTimes") int inHosTimes);

    //上传wifi断开信息
    @POST(api_iotCenter + "/DeviceInfo/AddDeviceLogRecord")
    Call<RCRespone.LogResponse> AddDeviceLogRecord(@Body RCRequest.PostWifiBean bean);


    // TODO: 2019/8/14 获取服务器版本号
    @GET()
    Call<VersionAndApk> GetVersionAndApk(@Url String path);
}
