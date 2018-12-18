package com.cheerslife.tv;

import android.util.Log;

import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.model.nursedoc.NurseShareData;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.lib_common.rabbit.SubscriberManager;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.TimeUtils;

import java.util.ArrayList;


public class TVApp extends BaseApplication {
    private static final String TAG = "TVApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: ");
        startUI();
//        SkinManager.getInstance().init(this);
    }

    @Override
    public void initThrid() {
        super.initThrid();
        ArrayList<String> routKey = new ArrayList<>();
        routKey.add("lifescreen.datacenter.nurseitem.O000000003");
        routKey.add("lifescreen.datacenter.patientinfo.O000000003");
        routKey.add("lifescreen.datacenter.medorder.O000000003");
        RabbitConfig config = new RabbitConfig.Builder()
                .host("192.168.200.144")
                .rotingKeyArray(routKey)
                .exchange("SmartScreenBus")
                .port(5672)
                .subscriber(SubscriberManager.getInstance())
                .userName("nursecenter")
                .password("nursecenter")
                .type("topic")
                .build();
        RabbitMQManager.getInstance().init(config);
        RabbitMQManager.getInstance().connectMQ();
    }

    @Override
    public void initModule() {
        RCRequest request = new RCRequest(Plat.OFFICEID);
        //临时写法 ，后期考虑网络数据分段聚合
        NurseCloudService.initRestfulApi();
        HttpRestCloudService.initRestfulApi();
        HttpRestCloudService.GetConfigInfo(null);
        HttpRestCloudService.findNurseItem(request, null);
        HttpRestCloudService.findNurseRecordByOfficeID(request, null);
        HttpRestCloudService.findDoctorAll(null);
        HttpRestCloudService.findNurseByOffice(request, null);
        HttpRestCloudService.findUserGroupByOfficeId(new RCRequest.NurseGroupRequest(Plat.OFFICEID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE)),
                null);
        HttpRestCloudService.findGroupBedRelationByOfficeID(request, null);
//        HttpRestCloudService.findNurseBedByOffice(request, null);
        HttpRestCloudService.findOfficeAll(null);
        HttpRestCloudService.findBedFileAll(request, null);
        HttpRestCloudService.findPatients(request, null);
        HttpRestCloudService.findAllPatientsEvent(request, null);
        HttpRestCloudService.findPatientCost(request, null);
        HttpRestCloudService.findAllEducation(request, null);
        HttpRestCloudService.findAllDutyDoctor(request, null);
        HttpRestCloudService.findTransBedRecordByToDay(request, null);
        HttpRestCloudService.findMemorandumByTime(new RCRequest.NoteRequest(Plat.OFFICEID, "2018-12-01"),
                null);


        HttpRestCloudService.findAllScheTypeByOfficeIDAllHaving(request, null);
        HttpRestCloudService.findSchedilingInfoRecordByDateOfficed(request, null, null);

        HttpRestCloudService.findResponsibilityGroupByOfficeId(request, null);


        HttpRestCloudService.findNurseBedByOffice(request.officeID, TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE), null);

        HttpRestCloudService.findNursingDetailByOfficeID(request, null);
        HttpRestCloudService.getNurseItemExeRecordListByOfficeID(request, null);

        HttpRestCloudService.getAllBindInternetThingsPatient(request, null);

        //初始化各模块分享数据源
        ScheduleShareData.getInstance();
        NurseShareData.getInstance();
    }

    protected void startUI() {
        String uiConfig = ResourcesUtils.raw2String(R.raw.ui);
        UIService.getInstance().loadConfig(uiConfig);
    }
}
