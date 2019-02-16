package com.cheerslife.tv.pro_nursedoc.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;
import android.util.Log;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.Event;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.model.nursedoc.C_Group;
import com.cheerslife.lib_common.model.nurseitem.C_Patient;
import com.cheerslife.lib_common.model.schedule.C_DaySchedule;
import com.cheerslife.lib_common.model.schedule.ScheduleShareData;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.arrange.P_NurseBedInfo;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.nurse.P_NurseDocRelationBed;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.patient.P_PatientEvent;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.tv.pro_nursedoc.pojos.Group;
import com.cheerslife.tv.pro_nursedoc.pojos.NurseDetail;
import com.cheerslife.tv.pro_nursedoc.pojos.PatientPlan;
import com.cheerslife.tv.pro_nursedoc.pojos.Plan;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;


import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;
import retrofit2.Call;

public class NuDocViewModel extends AbsAndroidViewModel {
    public NuDocViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
        nurseDetailMap.clear();
        planLiveDate.clear();
        groupMap.clear();
    }

    @Override
    public void init(Context cx, Object... params) {
    }

    /**
     * 获取所有护士
     */
    public AbsMutableLiveData<List<P_Nurse>> nurseList = new AbsMutableLiveData<List<P_Nurse>>() {
        RealmResults<P_Nurse> realmResults2;
        List<P_Nurse> list = Lists.newLinkedList();

        @Override
        protected void onActive() {
            super.onActive();
            realmResults2 = Plat.getRealm().where(P_Nurse.class).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true)
                    .not().equalTo("Position", "护士长").findAllAsync();
            realmResults2.addChangeListener(nurseList1 -> {
                list.clear();
                List<P_Nurse> nurses = Plat.getRealm().where(P_Nurse.class).equalTo("OfficeID", Plat.OFFICEID)
                        .equalTo("Position", "护士长").equalTo("isNew", true).findAll();
                if (nurses != null)
                    list.addAll(nurses);
                list.addAll(nurseList1);
                postValue(list);
                EventUtils.postEvent(new Event.AllNurseEvent(list));
            });


        }

        @Override
        protected void onInactive() {
            super.onInactive();
            realmResults2.removeAllChangeListeners();
        }
    };

    /**
     * 获取当前护士信息
     * */
    /**
     * 获取护理病人详细信息 非同步
     */
    private Map<Integer, MutableLiveData<NurseDetail>> nurseDetailMap = Maps.newLinkedHashMap();

    public MutableLiveData<NurseDetail> getDetaildLiveData(int UUID) {
        if (nurseDetailMap.containsKey(UUID)) {
            return nurseDetailMap.get(UUID);
        }
        MutableLiveData<NurseDetail> livaeData = new MutableLiveData<NurseDetail>() {
            int ID = UUID;

            P_Nurse nurse;
            NurseDetail nurseDetail;

            @Override
            protected void onActive() {
                super.onActive();
                nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UUID", ID).equalTo("isNew", true).findFirstAsync();
                RealmObject.addChangeListener(nurse, p_nurse -> {
                    nurseDetail = new NurseDetail();
                    if (p_nurse == null)
                        p_nurse = new P_Nurse();
                    nurseDetail.nurse = p_nurse;
                    if (nurseDetail.nurse != null) {
                        P_Office office = Plat.getRealm().where(P_Office.class).equalTo("UUID",
                                nurseDetail.nurse.getOfficeID().hashCode()).equalTo("isNew", true).findFirst();
                        nurseDetail.officeName = office.getOfficeName();
                    }
                    setValue(nurseDetail);
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                RealmObject.removeAllChangeListeners(nurse);
                nurseDetailMap.remove(UUID);
            }
        };
        nurseDetailMap.put(UUID, livaeData);
        return livaeData;
    }

    /**
     * 获取当天责任组
     */
    private Map<String, AbsMutableLiveData<List<Group>>> groupMap = Maps.newLinkedHashMap();

    // format yyyy--MM-dd  日期
    public AbsMutableLiveData<List<Group>> getGroupLiveData(@NonNull String format) {
        format = TimeUtils.getNowFormatTime(TimeUtils.SDF_DATE);
        if (groupMap.containsKey(format)) {
            return groupMap.get(format);
        }
        final String finalFormat = format;
        AbsMutableLiveData<List<Group>> livaeData = new AbsMutableLiveData<List<Group>>() {
            String dateStr = finalFormat;
            RealmResults<P_UserGroup> userGroups;
            Map<String, Group> groups = Maps.newLinkedHashMap();

            @Override
            protected void onActive() {
                super.onActive();
                userGroups = Plat.getRealm().where(P_UserGroup.class)
                        .equalTo("queryDate", dateStr)
                        .sort("Order", Sort.ASCENDING)
                        .equalTo("isNew", true).findAllAsync();
                userGroups.addChangeListener(p_userGroups -> {
                    groups.clear();
                    for (P_UserGroup userGroup : p_userGroups) {
                        String string = userGroup.getGroupName();
                        setNurseList(userGroup, groups);
                    }
                    ArrayList<Group> list = new ArrayList<Group>(groups.values());
                    list.sort(((o1, o2) -> {
                        if (o1.userGroup.getOrder() > o2.userGroup.getOrder()) {
                            return 1;
                        } else {
                            return -1;
                        }
                    }));
                    postValue(list);
                    List<C_Group> c_groups = Lists.newArrayList();
                    for (Group group : new ArrayList<Group>(groups.values())) {
                        C_Group c_group = new C_Group();
                        c_group.beds = group.beds;
                        c_group.nurses = group.nurses;
                        c_group.userGroup = group.userGroup;
                        c_groups.add(c_group);
                    }
                    EventUtils.postEvent(new Event.NurseGroupEvent(c_groups));
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                if (userGroups != null)
                    userGroups.removeAllChangeListeners();
                if (groupMap.containsKey(finalFormat)) {
                    groupMap.remove(finalFormat);
                }
            }


        };
        groupMap.put(format, livaeData);
        return livaeData;
    }
    private void setNurseList(P_UserGroup userGroup, Map<String, Group> groups) {
        if (userGroup.getParentID() == null) {
            //添加大组
//                            if (userGroup.getMembers() != null
//                                    && userGroup.getMembers().size() > 0) {

            Group group = groups.get(userGroup.getUserGroupID());
            if (group == null) {
                group = new Group();
                group.userGroup = userGroup;
                groups.put(userGroup.getUserGroupID(), group);
            } else {
                group.userGroup = userGroup;
                return;
            }
            produce(group, null);
//                            }
        } else {
            //添加小组
            Group group = groups.get(userGroup.getParentID());
            if (group == null) {
                group = new Group();
                groups.put(userGroup.getParentID(), group);
            }
//                            biggroups.add(group);
            produce(group, userGroup);
        }
    }

    private void produce(Group group, P_UserGroup userG) {
        P_UserGroup userGroup = null;
        if (userG != null)
            userGroup = userG;
        else
            userGroup = group.userGroup;
        Set<P_Nurse> lists;
        if (group.nurses == null) {
            group.nurses = Sets.newTreeSet(new Comparator<P_Nurse>() {
                @Override
                public int compare(P_Nurse o1, P_Nurse o2) {
                    if (o1.auxSub != null)
                        return -1;
                    else if (o2.auxSub != null)
                        return 1;
                    return 1;
                }
            });
        }
        lists = group.nurses;
        LinkedHashMap<String, P_Patient> map;
        if (group.beds == null) {
            group.beds = Maps.newLinkedHashMap();
        }
        map = group.beds;
        if (userGroup == null)
            return;

        if (userGroup.getMembers() != null)
            for (P_GroupMembers members : userGroup.getMembers()) {
                P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", members.getUserID())
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                nurse = Plat.getRealm().copyFromRealm(nurse);
                if (members.isGroupLeader()) {
                    nurse.auxSub = new P_Nurse.AuxSub(true);
                }
                if (group.nurses.size() == 0)
                    lists.add(nurse);
                else {
                    AtomicBoolean isSame = new AtomicBoolean(false);
                    P_Nurse finalNurse = nurse;
                    group.nurses.stream().forEach(ac -> {
                        if (ac.getUserID().equals(finalNurse.getUserID())) {
                            isSame.set(true);
                        }
                    });
                    if (!isSame.get())
                        lists.add(nurse);
                }

            }

        RealmResults<P_GroupBedRelation> bedRelations = Plat.getRealm().where(P_GroupBedRelation.class).equalTo("UserGroupID",
                userGroup.getUserGroupID()).equalTo("isNew", true)
                .equalTo("OfficeID", Plat.OFFICEID).findAll();
        if (bedRelations != null) {
            for (P_GroupBedRelation bedRelation : bedRelations) {
                P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo())
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                if (bed != null) {
                    P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bed.getBedNo()).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true).findFirst();
                    map.put(bed.getBedNo(), patient);
                }
            }
        }
    }

    /**
     * 根据护理人员userid获取病人和护理项目集合  未完成 响应式背包问题有待解决
     */
    private Map<String, AbsMutableLiveData<List<PatientPlan>>> patientPlanMap = Maps.newLinkedHashMap();

    public AbsMutableLiveData<List<PatientPlan>> getPatientPlanDate(String userID) {
        if (patientPlanMap.containsKey(userID)) {
            return patientPlanMap.get(userID);
        }
        AbsMutableLiveData liveData = new AbsMutableLiveData() {
            List<PatientPlan> planList = Lists.newLinkedList();
            RealmResults<P_NurseBedInfo> bedInfos;
            RealmChangeListener<RealmResults<P_NurseBedInfo>> realmChangeListener = new RealmChangeListener<RealmResults<P_NurseBedInfo>>() {
                @Override
                public void onChange(RealmResults<P_NurseBedInfo> p_nurseBedInfos) {
                    if (p_nurseBedInfos != null && p_nurseBedInfos.size() > 0) {
                        for (P_NurseBedInfo bedInfo : p_nurseBedInfos) {
                            PatientPlan plan = new PatientPlan();
                            P_Bed p_bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo",
                                    bedInfo.getHISBedNo()).equalTo("isNew", true).findFirst();
                            P_Patient p_patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNo", p_bed.getBedNo())
                                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                            plan.patient = p_patient;
                        }
                    }
                }
            };

            @Override
            protected void onActive() {
                super.onActive();
                planList.clear();
                bedInfos = Plat.getRealm().where(P_NurseBedInfo.class).equalTo("UserID", userID)
                        .equalTo("isNew", true)
                        .findAllAsync();
                bedInfos.removeAllChangeListeners();
                bedInfos.addChangeListener(realmChangeListener);
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                if (bedInfos != null)
                    bedInfos.removeAllChangeListeners();
            }
        };
        patientPlanMap.put(userID, liveData);
        return liveData;
    }

    private Map<Integer, AbsMutableLiveData<Plan>> planLiveDate = Maps.newLinkedHashMap();

    public AbsMutableLiveData<Plan> getPlanLiveDate(int UUID) {
        if (planLiveDate.containsKey(UUID))
            return planLiveDate.get(UUID);
        AbsMutableLiveData<Plan> mutableLiveData = new AbsMutableLiveData<Plan>() {
            P_Nurse doc;

            @Override
            protected void onActive() {
                super.onActive();
                doc = Plat.getRealm().where(P_Nurse.class).equalTo("UUID", UUID)
                        .equalTo("isNew", true).findFirstAsync();
                RealmObject.addChangeListener(doc, nurseDoc -> {
                    postValue(getPatientNurseItem(nurseDoc));
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                RealmObject.removeAllChangeListeners(doc);
                planLiveDate.remove(UUID);
            }
        };
        planLiveDate.put(UUID, mutableLiveData);
        return mutableLiveData;
    }

    public Plan getPatientNurseItem(P_Nurse doc) {
        Plan plan;
        ScheduleShareData data = ScheduleShareData.getInstance();

        plan = getBanCiFromDutyGroup(doc, data.c_daySchedule);
        if (plan == null)
            plan = new Plan();
//        NurseShareData data1 = NurseShareData.getInstance();
//        plan = getBanCiFromGroup(doc, data1.c_group);
        P_GroupMembers members = Plat.getRealm().where(P_GroupMembers.class)
                .equalTo("UserID", doc.getUserID()).equalTo("isNew", true).findFirst();
        if (members != null) {
            P_UserGroup userGroup = Plat.getRealm().where(P_UserGroup.class)
                    .equalTo("UserGroupID", members.getUserGroupID()).equalTo("isNew", true)
                    .findFirst();
            Map<String, Group> groups = Maps.newLinkedHashMap();
            if (userGroup != null) {
                if (userGroup.getParentID() != null) {
                    P_UserGroup userGroup1 = Plat.getRealm().where(P_UserGroup.class)
                            .equalTo("UserGroupID", userGroup.getParentID()).equalTo("isNew", true)
                            .findFirst();
                    if (userGroup1 != null) {
                        setNurseList(userGroup1, groups);
                        List<P_UserGroup> list = Plat.getRealm().where(P_UserGroup.class)
                                .equalTo("ParentID", userGroup1.getUserGroupID()).equalTo("isNew", true)
                                .findAll();
                        if (list != null) {
                            for (P_UserGroup userGroup2 : list) {
                                setNurseList(userGroup2, groups);
                            }
                        }
                    }
                } else
                    setNurseList(userGroup, groups);
            }
            if (groups != null && groups.size() > 0) {
                ArrayList list = new ArrayList<>(groups.values());
                if (list.size() > 0) {
                    Group group = (Group) list.get(0);
                    plan.groupName = group.userGroup.getGroupName();
                    plan.nurses.clear();
                    plan.nurses.addAll(group.nurses);
                }


            }

        }

        List<P_NurseDocRelationBed> bedList = Plat.getRealm().where(P_NurseDocRelationBed.class).equalTo("OfficeID", Plat.OFFICEID)
                .equalTo("isNew", true)
                .equalTo("UserID", doc.getUserID()).findAll();
        if (bedList != null) {
            bedList = new LinkedList<>(bedList);
            bedList.sort((o1, o2) -> {
                P_Bed bed1 = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", o1.getHISBedNo())
                        .equalTo("isNew", true)
                        .equalTo("OfficeID", Plat.OFFICEID).findFirst();

                P_Bed bed2 = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", o2.getHISBedNo())
                        .equalTo("isNew", true)
                        .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                if (bed1 == null)
                    return 1;
                if (bed2 == null)
                    return -1;
                if (bed1.getOrderindex() > bed2.getOrderindex())
                    return 1;
                return -1;
            });
            for (P_NurseDocRelationBed bed : bedList) {
                P_Bed bed1 = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bed.getHISBedNo())
                        .equalTo("isNew", true)
                        .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                if (bed1 == null)
                    continue;
                P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bed1.getBedNo())
                        .equalTo("isNew", true).equalTo("OfficeID", Plat.OFFICEID)
                        .findFirst();
                if (patient != null) {
                    C_Patient planPatient = new C_Patient();
                    planPatient.p_patient = patient;
                    planPatient.p_bed = bed1;
                    P_PatientEvent event = Plat.getRealm().where(P_PatientEvent.class)
                            .equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes())
                            .equalTo("OfficeID", patient.getOfficeID())
                            .equalTo("isNew", true)
                            .beginGroup()
                            .equalTo("EventName", "病危")
                            .or()
                            .equalTo("EventName", "病重")
                            .endGroup()
                            .findFirst();
                    if (event != null) {
                        if ("病危".equals(event.getEventName()))
                            planPatient.patientStatus = "病危";
                        else if ("病重".equals(event.getEventName()))
                            planPatient.patientStatus = "病重";
                        else
                            planPatient.patientStatus = "";
                    } else
                        planPatient.patientStatus = "";
                    List<P_NurseItemRecord> nurseItemRecords = Plat.getRealm().where(P_NurseItemRecord.class).equalTo("InHosID", patient.getInHosID())
                            .equalTo("InHosTimes", patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("isNew", true)
                            .findAll();
                    List<P_NurseTempItemCondition> itemConditions = Plat.getRealm().where(P_NurseTempItemCondition.class).equalTo("InHosID", patient.getInHosID()).equalTo("InHosTimes",
                            patient.getInHosTimes()).equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAll();
                    if (nurseItemRecords != null) {
                        for (P_NurseItemRecord record : nurseItemRecords) {
                            C_Patient.PlanPatientItem planPatientItem = new C_Patient.PlanPatientItem();
                            planPatientItem.itemRecord = record;

                            P_NurseItemSub itemSub = Plat.getRealm().where(P_NurseItemSub.class).equalTo("PeriodID", record.getPeriodID())
                                    .equalTo("ItemID", record.getItemID())
                                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                            List<P_NurseItemRecordDetail> itemRecordDetail = Plat.getRealm().where(P_NurseItemRecordDetail.class).equalTo("OfficeID", Plat.OFFICEID)
                                    .equalTo("DetailId", record.getDetailID()).equalTo("isNew", true).findAll();
                            planPatientItem.itemRecordDetail.clear();
                            planPatientItem.itemRecordDetail.addAll(itemRecordDetail);
                            if (itemSub != null) {
                                planPatientItem.itemSub = itemSub;
                                List<P_RemindData> itemExeRecords = Plat.getRealm().where(P_RemindData.class).equalTo("InHosID", patient.getInHosID())
                                        .equalTo("InHosTimes", patient.getInHosTimes())
                                        .equalTo("PeriodID", record.getPeriodID())
                                        .equalTo("OfficeID", Plat.OFFICEID).sort("TimeRecord", Sort.ASCENDING).equalTo("isNew", true).findAll();
                                if (itemExeRecords != null) {
                                    planPatientItem.itemExeRecord.addAll(itemExeRecords);

                                }
                            }
                            planPatient.items.add(planPatientItem);
                        }
                    }

                    if (itemConditions != null) {
                        for (P_NurseTempItemCondition condition : itemConditions) {
                            C_Patient.PlanPatietTempItem tempItem = new C_Patient.PlanPatietTempItem();
                            P_NurseTempItem nurseTempItem = Plat.getRealm().where(P_NurseTempItem.class).equalTo("FrequencyID", condition.getConditionID())
                                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                            P_NurseItem nurseItem = Plat.getRealm().where(P_NurseItem.class).equalTo("ItemID",
                                    nurseTempItem.getItemID()).equalTo("OfficeID", Plat.OFFICEID)
                                    .equalTo("isNew", true).findFirst();
                            tempItem.tempItemCondition = condition;
                            tempItem.tempItem = nurseTempItem;
                            tempItem.nurseItem = nurseItem;

                            List<P_RemindData> itemExeRecords = Plat.getRealm().where(P_RemindData.class).equalTo("InHosID", patient.getInHosID())
                                    .equalTo("InHosTimes", patient.getInHosTimes())
                                    .equalTo("PeriodID", condition.getConditionID())
                                    .equalTo("OfficeID", Plat.OFFICEID).sort("TimeRecord", Sort.ASCENDING).equalTo("isNew", true).findAll();
                            if (itemExeRecords != null) {
                                tempItem.itemExeRecord.addAll(itemExeRecords);
                            }
                            planPatient.itemTemp.add(tempItem);
                        }
                    }
                    plan.patients.add(planPatient);
                }
            }
        }
        return plan;
    }

    private Plan getBanCiFromDutyGroup(P_Nurse doc, C_DaySchedule c_daySchedule) {
        if (c_daySchedule != null && c_daySchedule.banCiTreeMap != null) {
            Set<String> keyNames = c_daySchedule.banCiTreeMap.keySet();
//            Collection<C_DaySchedule.BanCi> banCis
            if (keyNames != null) {
                for (String key : keyNames) {
                    C_DaySchedule.BanCi banCis = c_daySchedule.banCiTreeMap.get(key);
                    if (ifContainNurse(doc, banCis.nurses)) {
                        Plan plan = new Plan();
                        plan.groupName = key;
                        plan.beds = banCis.beds;
                        plan.nurses = banCis.nurses;
                        return plan;
                    }
                }
            }

            C_DaySchedule.BanCi bigBanci = c_daySchedule.bigBanCi;
            C_DaySchedule.BanCi smallBanCi = c_daySchedule.smallBanCi;
            if (bigBanci != null) {
                if (ifContainNurse(doc, bigBanci.nurses)) {
                    Plan plan = new Plan();
                    plan.groupName = "大夜";
                    plan.beds = bigBanci.beds;
                    plan.nurses = bigBanci.nurses;
                    return plan;
                }
            }
            if (smallBanCi != null) {
                if (ifContainNurse(doc, smallBanCi.nurses)) {
                    Plan plan = new Plan();
                    plan.groupName = "小夜";
                    plan.beds = smallBanCi.beds;
                    plan.nurses = smallBanCi.nurses;
                    return plan;
                }
            }
        }
        return null;
    }

    private Plan getBanCiFromGroup(P_Nurse doc, List<C_Group> groups) {
        if (groups == null)
            return null;
        for (C_Group group : groups) {
            if (group.nurses != null) {
                if (ifContainNurse(doc, new LinkedList<>(group.nurses))) {
                    Plan plan = new Plan();
                    plan.beds = new LinkedList(group.beds.values());
                    plan.nurses = new LinkedList<>(group.nurses);
                    return plan;
                }
            }
        }
        return null;
    }


    private boolean ifContainNurse(P_Nurse doc, List<P_Nurse> p_nurses) {
        if (p_nurses == null) return false;
        for (P_Nurse nurse : p_nurses) {
            if (doc.getOfficeID().equals(nurse.getOfficeID())
                    && doc.getUserID().equals(nurse.getUserID())) {
                return true;
            }
        }
        return false;
    }


    /**
     * 获取该护士最近3个月排版信息数据
     */
    public Call<RCRespone.NursePlanThreeSchedule> getThreeMonthPlan(int UUID, Callback<List<P_ThreePlanSchedule>> callback) {
        P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UUID", UUID).equalTo("isNew", true).findFirst();
        Date date=new Date();
        Calendar calendar = Calendar.getInstance(); //得到日历
        calendar.setTime(date);//把当前时间赋给日历
        calendar.add(Calendar.MONTH, -3);  //设置为前n月
        calendar.set(Calendar.DAY_OF_MONTH,1);
        calendar.set(Calendar.HOUR_OF_DAY,0);
        calendar.set(Calendar.MINUTE,0);calendar.set(Calendar.SECOND,0);
        Date before=calendar.getTime();
        calendar.add(Calendar.MONTH,4);
        int maxDay=calendar.getActualMaximum(Calendar.DATE);
        calendar.set(Calendar.DAY_OF_MONTH,maxDay);
        Date after=calendar.getTime();
        RCRequest.NurseThreePlanRequest request = new RCRequest.NurseThreePlanRequest(
                Plat.OFFICEID, nurse.getUserID(), before, after);
        return HttpRestCloudService.findNurseBedByOffice(request, callback);
    }

    /******************数据源获取************w网络+数据库+缓存************************/

}
