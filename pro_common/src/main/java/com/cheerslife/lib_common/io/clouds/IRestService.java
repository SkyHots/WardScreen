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
    String api_iotCenter = "/api/centerManager";
    String api_rescenter = "/api/resourceCenter";

    @PUT(api_visualCenter+"/ScreenBase/GetLargeScreenBaseConfig")
    Call<RCRespone.ServerTimeRes> GetLargeScreenBaseConfig(@Body RequestBody requestBody);

    /**
     * 获取医院信息名称
     */
    @GET(api_visualCenter + "/ScreenBase/GetHospitalName")
    Call<RCRespone.HospitalNameInfoRes> GetHospitalName();

    /**
     * 获取已存在的科室名称
     */
    @GET(api_visualCenter + "/ScreenBase/FindOfficeAll")
    Call<RCRespone.OfficeNamesInfoRes> FindOfficeNames();


    /**
     * 获取颜色配置信息
     */
    @GET(api_iotCenter + "/ColorConfig/FindColorConfigAll")
    Call<RCRespone.ConfigInfoRes> GetConfigInfo();

    /**
     * 科室病人等配置信息
     */
    @GET(api_visualCenter + "/Nurse/FindOffice_ConfigByOfficeID")
    Call<RCRespone.GetOfficeConfigRes> FindOffice_ConfigByOfficeID(@Query("OfficeId") String officeID);


    /**
     * 获取当前科室所有的护理项目信息
     */
    @GET(api_visualCenter + "/NurseItem/FindNurseItem")
    Call<RCRespone.NurseItemInfoRes> FindNurseItem(@Query("officeID") String officeID);

    /**
     * 获取护理项目记录信息
     */
    @GET(api_visualCenter + "/NurseItem/FindNurseRecordByOfficeID")
    Call<RCRespone.NurseItemRecordInfoRes> FindNurseRecordByOfficeID(@Query("officeID") String officeID);

    /**
     * 获取护理项目记录明细信息
     */
    @GET(api_visualCenter + "/NurseItem/FindNursingDetailByOfficeID")
    Call<RCRespone.NurseItemRecordDetailInfoRes> FindNursingDetailByOfficeID(@Query("officeID") String officeID);


    @GET(api_visualCenter + "/NurseItem/FindConditionsItemSetByItemId")
    Call<RCRespone.NurseTempItemInfoRes> FindConditionsItemSetByItemId(@Query("officeID") String officeID, @Query("itemID") String itemID);

    /**
     * 查获取体温项目的明细信息
     **/
    @GET(api_visualCenter + "/NurseItem/FindRecordsByConditionId")
    Call<RCRespone.NurseTempItemConditionInfoRes> FindRecordsByConditionId(@Query("officeID") String officeID, @Query("conditionId") String FrequencyID);


    /**
     * 查询所有科室
     */
    @GET(api_visualCenter + "/ScreenBase/FindOfficeAll")
    Call<RCRespone.OfficeInfoRes> FindOfficeAll();

    /**
     * 获取所有的床位信息
     */
    @GET(api_visualCenter + "/ScreenBase/FindBedFileAll")
    Call<RCRespone.BedInfoRes> FindBedFileAll(@Query("OfficeID") String officeID);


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

    /**
     * 获取当前科室教育资源
     */
    @GET(api_visualCenter + "/Education/FindNursingEducationByOffice")
    Call<RCRespone.EduInfoRes> FindAllEducation(@Query("OfficeID") String officeID);

    @GET(api_rescenter + "/FileUpload/GetPdfFormat")
    Call<RCRespone.GetPdfFormatRes> GetPdfFormat(@Query("url") String officeID);


    /**
     * 获取所有医生
     */
    @GET(api_visualCenter + "/Doctor/FindDoctorByAll")
    Call<RCRespone.DoctorInfoRes> FindDoctorByAll();


    /**
     * 查询当前科室所有护士信息
     */
    @GET(api_visualCenter + "/Nurse/FindStaffAllByStaffType")
    Call<RCRespone.NurseInfoRes> FindNurseByOffice(@Query("OfficeID") String officeID);


    /**
     * 查询当前科室所有护士分组信息
     */
    @GET(api_visualCenter + "/OrderClass/FindUserGroupByOfficeId")
    Call<RCRespone.NurseGroupInfoRes> FindUserGroupByOfficeId(@Query("OfficeID") String officeID, @Query("currentDate") String format);


    /**
     * 获取护士分组管床信息
     */
    @GET(api_visualCenter + "/OrderClass/FindScheduling_GroupBedRelationByOfficeID")
    Call<RCRespone.NurseBedGroupInfoRes> FindGroupBedRelationByOfficeID(@Query("OfficeID") String officeID);


    /**
     * 获取当前科室的护士管床信息
     */
    @GET(api_visualCenter + "/Nurse/FindBedFileByUserBedOffice")
    Call<RCRespone.BedFileByUserInfoRes> FindBedFileByUserBedOffice(@Query("officeid") String officeID, @Query("appDate") String appDate);

    /**
     * 根据护士ID和起止时间 获取近期排版
     */
    @GET(api_visualCenter + "/Nurse/FindSchdulingByDate")
    Call<RCRespone.NursePlanThreeSchedule> FindSchdulingByDate(@Query("OfficeID") String officeID, @Query("UserID") String userID,
                                                               @Query("start") String start, @Query("end") String end);

    /**
     * 获取所有的值班医生
     */
    @GET(api_visualCenter + "/OrderClass/FindDoctorDutyRelativeByOfficeID")
    Call<RCRespone.DutyDoctorInfoRes> FindAllDutyDoctor(@Query("OfficeID") String officeID);

    @GET(api_visualCenter + "/OrderClass/FindDoctorDutyRelativeByOfficeID")
    Observable<RCRespone.DutyDoctorInfoRes> FindAllDutyDoctorObser(@Query("OfficeID") String officeID);

    /**
     * 获取转床信息
     */
    @GET(api_visualCenter + "/TransBed/FindTransBedRecordByToDay")
    Call<RCRespone.BedExchangeInfoRes> FindTransBedRecordByToDay(@Query("OfficeID") String officeID);

    /**
     * 转床增加接口
     **/
    @Headers({"Content-Type: application/json"})
    @PUT(api_visualCenter + "/TransBed/InsertTransBedRecord")
    Call<RCRespone> InsertTransBedRecord(@Body RequestBody requestBody);

    @Headers({"Content-Type: application/json"})
    @HTTP(method = "DELETE", path = api_visualCenter + "/TransBed/DeleteTransBedRecord", hasBody = true)
    Call<RCRespone> DeleteTransBedRecord(@Body RequestBody requestBody);

    /**
     * 获取便签信息
     */
    @GET(api_visualCenter + "/Memorandum/FindMemorandumByTime")
    Call<RCRespone.NoteInfoRes> FindMemorandumByTime(@Query("OfficeID") String officeID, @Query("time") String time);

    /**
     * 新增便签信息
     */
    @PUT(api_visualCenter + "/Memorandum/InsertMemorandum")
    Call<RCRespone> InsertMemorandum(@Body RequestBody requestBody);

    /**
     * 更新便签信息
     */
    @PUT(api_visualCenter + "/Memorandum/UpdateMemorandum")
    Call<RCRespone> UpdateMemorandum(@Body RequestBody bodu);

    /**
     * 删除便签信息
     */
    @HTTP(method = "DELETE", path = api_visualCenter + "/Memorandum/DeleteMemorandum", hasBody = true)
    Call<RCRespone> DeleteMemorandum(@Body RequestBody bodu);


    /**
     * 获取借出物信息
     **/
    @GET(api_visualCenter + "/ReceiptRecord/FindReceiptRecord")
    Call<RCRespone.ReceiptInfoRes> FindReceiptRecord(@Query("officeID") String officeID);

    /**
     * 归还借出物信息
     */
    @PUT(api_visualCenter + "/ReceiptRecord/UpdateReceiptRecord")
    Call<RCRespone> UpdateReceiptRecord(@Body RequestBody bodu);

    /**
     * 新增借出物品
     */
    @PUT(api_visualCenter + "/ReceiptRecord/InsertReceiptRecord")
    Call<RCRespone> InsertReceiptRecord(@Body RequestBody bodu);

    /**
     * 查询科室电话信息
     * */
    @GET(api_visualCenter+"/ScreenBase/FindTelephoneOfficeDirectoryByOfficeID")
    Call<RCRespone.TelPhoneInfoRes> FindTelephoneOfficeDirectoryByOfficeID(@Query("officeID") String officeID);

    /***
     *  按科室查询所有班次
     * */
    @GET(api_visualCenter + "/OrderClass/FindAllScheTypeByOfficeIDAllHaving")
    Call<RCRespone.ScheduleTypeInfoRes> FindAllScheTypeByOfficeIDAllHaving(@Query("OfficeID") String officeID);


    /**
     * 查询一天的排班信息
     **/
    @GET(api_visualCenter + "/OrderClass/FindSchedilingInfoRecordByDateOfficeID")
    Call<RCRespone.SchedulingInfoRes> FindSchedilingInfoRecordByDateOfficeID(@Query("OfficeID") String officeID,
                                                                             @Query("appDate") String appDate);


    /**
     * 查询当前科室下责任分组信息
     **/
    @GET(api_visualCenter + "/OrderClass/FindResponsibilityGroupByOfficeId")
    Call<RCRespone.ResponsibilityGroupInfoRes> FindResponsibilityGroupByOfficeId(@Query("officeid") String officeID);


    /**
     * 获取科室下已经绑定物联设备的病人
     **/
    @GET(api_visualCenter + "/Iot/GetIotMeasureInfoVMs")
    Call<RCRespone.BindInternetThingsPatient> getBindInternetThingsPatient(@Query("officeid") String officeID);

    /**
     * 获取护理项目的提醒数据
     **/
    @GET(api_visualCenter + "/NurseItem/GetNurseItemExeRecordListByOfficeID")
    Call<RCRespone.NurseItemExeRecordInfoRes> GetNurseItemExeRecordListByOfficeID(@Query("officeid") String officeID);


    /**
     * 保存护理项目提醒数据
     **/
    @PUT(api_visualCenter + "/NurseItem/InsertReturnExeID")
    Call<RCRespone> InsertReturnExeID(@Body RequestBody requestBody);

    /**
     * 删除护理项目提醒数据
     **/
    @Headers({"Content-Type: application/json"})
    @HTTP(method = "DELETE", path = api_visualCenter + "/NurseItem/DeleteExeTime", hasBody = true)
    Call<RCRespone> DeleteExeTime(@Body RequestBody requestBody);

    /**
     * 获取某个患者的医嘱信息
     **/
    @GET(api_visualCenter + "/Patient/QueryMedordByInhosId")
    Call<RCRespone.DocAdviceInfoRes> QueryMedordByInhosId(@Query("inhosid") String inhosid, @Query("inhosTimes") int inhosTimes
            , @Query("officeid") String officeid, @Query("methodType") String methodType);

    /**
     * 获取某个患者护理记录单信息
     */
    @GET(api_visualCenter + "/Patient/GetAllSignsDetailRecord")
    Call<RCRespone.PatientAllSignDetailRecordInfoRes> GetAllSignsDetailRecord(@Query("officeid") String officeid, @Query("inhosid") String inhosid
            , @Query("StartTime") String StartTime);

    @PUT(api_visualCenter + "/Education/ModifyNursingEducationByPraiseNumber")
    Call<RCRespone.LikeEduLesson> likeEduLesson(@Body RequestBody requestBody);


    /**
     * 获取周排班
     */
    @GET(api_visualCenter + "/OrderClass/FindSchedulingRecordVMs")
    Call<RCRespone.FindSchedulingRecordVMs> FindSchedulingRecordVMs(@Query("officeId") String officeid, @Query("queryType") short queryType, @Query("startDateTime") @NonNull String startDateTime, @Query("endDateTime") @NonNull String endDateTime);

    /**
     * 获取护士职称 护士层级
     */
    @GET(api_visualCenter + "/ScreenBase/FindGenericDictionaryByType")
    Call<RCRespone.FindGenericDictionaryRes> FindGenericDictionaryByType(@Query("classtype") String classtype);

    /**
     * 获取某个患者的体温图信息
     */
    @GET(api_visualCenter + "/NurseItem/FindSignModifyNursingEducationByReadNumbersDetailRecordByInhosid")
    Call<RCRespone.FindSignsDetailRecordRes> FindSignsDetailRecordRes(@Query("inhosid") String inhosid, @Query("inhostimes") int inhostimes, @Query("days") int days);

    /**
     * 获取患者护理记录单列信息
     */
    @GET(api_visualCenter + "/Patient/GetAllSignsNameAsToColumns")
    Call<RCRespone.GetAllSignsNameAsToColumnsRes> GetAllSignsNameAsToColumns(@Query("officeId") String officeid);


    @PUT(api_visualCenter + "/Education/ModifyNursingEducationByReadNumber")
    Call<RCRespone> ModifyNursingEducationByReadNumber( @Body RequestBody requestBody);
}
