package com.cheerslife.tv.pro_nursedoc.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Looper;
import android.support.annotation.NonNull;
import android.widget.Button;
import android.widget.ImageButton;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.arrange.P_NurseBedInfo;
import com.cheerslife.plat.pojos.own.arrange.P_ThreePlanSchedule;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.tv.pro_nursedoc.pojos.ArrangePlan;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.pojos.Group;
import com.cheerslife.tv.pro_nursedoc.pojos.NurseDetail;
import com.cheerslife.tv.pro_nursedoc.pojos.Patient;
import com.cheerslife.tv.pro_nursedoc.pojos.PatientPlan;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Set;
import java.util.logging.Handler;

import javax.xml.transform.stream.StreamResult;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;
import io.realm.rx.CollectionChange;

public class NuDocViewModel extends AbsAndroidViewModel {
    public NuDocViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {
        nurseDetailMap.clear();
        groupMap.clear();
    }

    @Override
    public void init(Context cx, Object... params) {
    }

    /**
     * 获取所有护士
     */
    public AbsMutableLiveData<List<P_Nurse>> nurseList = new AbsMutableLiveData<List<P_Nurse>>() {
        RealmResults<P_Nurse> realmResults1;
        RealmResults<P_Nurse> realmResults2;
        List<P_Nurse> list = Lists.newLinkedList();

        @Override
        protected void onActive() {
            super.onActive();
            realmResults1 = Plat.getRealm().where(P_Nurse.class).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("Position", "护士长").findAllAsync();
            realmResults1.addChangeListener(nurseList1 -> {
                list.addAll(0, nurseList1);
                postValue(list);
            });
            realmResults2 = Plat.getRealm().where(P_Nurse.class).equalTo("OfficeID", Plat.OFFICEID)
                    .not().equalTo("Position", "护士长").findAllAsync();
            realmResults2.addChangeListener(nurseList1 -> {
                list.addAll(nurseList1);
                postValue(list);
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            realmResults1.removeAllChangeListeners();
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
                nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UUID", ID).findFirstAsync();
                RealmObject.addChangeListener(nurse, p_nurse -> {
                    nurseDetail = new NurseDetail();
                    if (p_nurse == null)
                        p_nurse = new P_Nurse();
                    nurseDetail.nurse = p_nurse;
                    if (nurseDetail.nurse != null) {
                        P_Office office = Plat.getRealm().where(P_Office.class).equalTo("UUID",
                                nurseDetail.nurse.getOfficeID().hashCode()).findFirst();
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
    public AbsMutableLiveData<List<Group>> getGroupLiveData(String format) {
        if (groupMap.containsKey(format)) {
            return groupMap.get(format);
        }
        AbsMutableLiveData<List<Group>> livaeData = new AbsMutableLiveData<List<Group>>() {
            String dateStr = format;
            RealmResults<P_UserGroup> userGroups;
            List<Group> groups = Lists.newArrayList();

            @Override
            protected void onActive() {
                super.onActive();
                userGroups = Plat.getRealm().where(P_UserGroup.class)
                        .equalTo("queryDate", dateStr)
                        .sort("Order", Sort.ASCENDING).findAllAsync();
                userGroups.addChangeListener(p_userGroups -> {
                    groups.clear();
                    for (P_UserGroup userGroup : p_userGroups) {
                        Group group = new Group();
                        groups.add(group);
                        group.userGroup = userGroup;
                        produce(group);
                    }
                    postValue(groups);
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                if (userGroups != null)
                    userGroups.removeAllChangeListeners();
            }

            private void produce(Group group) {
                P_UserGroup userGroup = group.userGroup;
                Set<P_Nurse> lists = Sets.newHashSet();
                group.nurses = lists;
                LinkedHashMap<String, P_Patient> map = Maps.newLinkedHashMap();
                group.beds = map;
                if (userGroup == null)
                    return;

                if (userGroup.getMembers() != null)
                    for (P_GroupMembers members : userGroup.getMembers()) {
                        P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", members.getUserID())
                                .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                        lists.add(nurse);
                    }

                RealmResults<P_GroupBedRelation> bedRelations = Plat.getRealm().where(P_GroupBedRelation.class).equalTo("UserGroupID",
                        userGroup.getUserGroupID())
                        .equalTo("OfficeID", Plat.OFFICEID).findAll();
                if (bedRelations != null) {
                    for (P_GroupBedRelation bedRelation : bedRelations) {
                        P_Bed bed = Plat.getRealm().where(P_Bed.class).equalTo("HISBedNo", bedRelation.getHISBedNo())
                                .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                        if (bed != null) {
                            P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bed.getBedNo()).equalTo("OfficeID", Plat.OFFICEID).findFirst();
                            map.put(bed.getBedNo(), patient);
                        }
                    }
                }
            }
        };
        groupMap.put(format, livaeData);
        return livaeData;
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
                                    bedInfo.getHISBedNo()).findFirst();
                            P_Patient p_patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNo", p_bed.getBedNo())
                                    .equalTo("OfficeID", Plat.OFFICEID).findFirst();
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

    /**
     * 获取该护士最近3个月排版信息数据
     */
    public void getThreeMonthPlan(int UUID, Callback<List<P_ThreePlanSchedule>> callback) {
        P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UUID", UUID).findFirst();
        RCRequest.NurseThreePlanRequest request = new RCRequest.NurseThreePlanRequest(
                Plat.OFFICEID, nurse.getUserID(),TimeUtils.getBeforMonth(3), new Date());
        HttpRestCloudService.findNurseBedByOffice(request, callback);
    }

    /******************数据源获取************w网络+数据库+缓存************************/

}
