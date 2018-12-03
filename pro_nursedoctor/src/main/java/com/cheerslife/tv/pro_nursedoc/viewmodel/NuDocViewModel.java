package com.cheerslife.tv.pro_nursedoc.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Looper;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Nurse;
import com.cheerslife.plat.pojos.own.arrange.P_GroupBedRelation;
import com.cheerslife.plat.pojos.own.arrange.P_GroupMembers;
import com.cheerslife.plat.pojos.own.arrange.P_UserGroup;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.plat.pojos.own.place.P_Office;
import com.cheerslife.tv.pro_nursedoc.pojos.ArrangePlan;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.cheerslife.tv.pro_nursedoc.pojos.Group;
import com.cheerslife.tv.pro_nursedoc.pojos.NurseDetail;
import com.cheerslife.tv.pro_nursedoc.pojos.Patient;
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
import java.util.Set;
import java.util.logging.Handler;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;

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
        new android.os.Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                getDoctorData().postValue(NuDocViewModel.test());
                getDutyGroups().postValue(NuDocViewModel.test1());
            }
        }, 3000);
    }


    private MutableLiveData<List<NuDoctor>> nuDoctors;

    public MutableLiveData<List<NuDoctor>> getDoctorData() {
        if (nuDoctors == null) {
            nuDoctors = new MutableLiveData<>();
        }
        return nuDoctors;
    }

    private MutableLiveData<List<DutyGroup>> dutyGroups;

    public MutableLiveData<List<DutyGroup>> getDutyGroups() {
        if (dutyGroups == null) {
            dutyGroups = new MutableLiveData<>();
        }
        return dutyGroups;
    }

    private MutableLiveData<NuDoctor> nuDoctor;

    public MutableLiveData<NuDoctor> getNuDoctor() {
        if (nuDoctor == null) {
            nuDoctor = new MutableLiveData<>();
        }
        return nuDoctor;
    }

    public void notifyNuDoctor(String id) {
        getNuDoctor().postValue(test3());
    }

    private MutableLiveData<DutyGroup> dutyGroup;

    public MutableLiveData<DutyGroup> getDutyGroup() {
        if (dutyGroup == null) {
            dutyGroup = new MutableLiveData<>();
        }
        return dutyGroup;
    }

    public void notifyGroup(String groupID, String date) {
        getDutyGroup().postValue(test4(date));
    }

    private MutableLiveData<List<Patient>> patient;

    public MutableLiveData<List<Patient>> getPatient() {
        if (patient == null) {
            patient = new MutableLiveData<>();
        }
        return patient;
    }

    public void notifyPatient() {
        getPatient().postValue(test5());
    }


    private MutableLiveData<List<ArrangePlan>> arrangePlans;

    public MutableLiveData<List<ArrangePlan>> getArrangePlans() {
        if (arrangePlans == null) {
            arrangePlans = new MutableLiveData<>();
        }
        return arrangePlans;
    }

    public void notifyArrangePlans() {
        getArrangePlans().postValue(test6());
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
    public Map<String, AbsMutableLiveData<List<Group>>> groupMap = Maps.newLinkedHashMap();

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
                Date date_Start;
                Date date_End;
                try {
                    date_Start = TimeUtils.SDF_DATE.parse("2018-12-02");
                    date_End = TimeUtils.SDF_DATE.parse("2018-11-26");
                } catch (ParseException e) {
                    return;
                }
                userGroups = Plat.getRealm().where(P_UserGroup.class)
                        .greaterThanOrEqualTo("StartDateTime", date_End)
                        .lessThanOrEqualTo("StartDateTime", date_Start)
                        .sort("Order", Sort.ASCENDING).findAllAsync();
                userGroups.addChangeListener(p_userGroups -> {
                    groups.clear();
                    for (P_UserGroup userGroup : p_userGroups) {
                        Group group = new Group();
                        groups.add(group);
                        group.userGroup = userGroup;
                        Set<P_Nurse> lists = Sets.newHashSet();
                        group.nurses = lists;
                        if (userGroup.getMembers() != null)
                            for (P_GroupMembers members : userGroup.getMembers()) {
                                P_Nurse nurse = Plat.getRealm().where(P_Nurse.class).equalTo("UserID", members.getUserID())
                                        .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                                lists.add(nurse);
                            }
                        LinkedHashMap<String, P_Patient> map = Maps.newLinkedHashMap();
                        group.beds = map;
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
                    postValue(groups);
                });
            }

            @Override
            protected void onInactive() {
                super.onInactive();
                if (userGroups != null)
                    userGroups.removeAllChangeListeners();
            }
        };
        groupMap.put(format, livaeData);
        return livaeData;
    }


    /******************数据源获取************w网络+数据库+缓存************************/
    private static List<NuDoctor> testDocs = Lists.newArrayList();

    private static List<NuDoctor> test() {
        testDocs.add(new NuDoctor("1", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("2", "周小忠", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("3", "张青青", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("4", "张青青", "副主任护师", "N3", ""));
        testDocs.add(new NuDoctor("5", "郑慧", "主任护师", "N5", ""));
        testDocs.add(new NuDoctor("6", "张青青", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("7", "陈冬银", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("8", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("9", "张青青", "", "N5", ""));
        testDocs.add(new NuDoctor("10", "朱秀琼", "主管护师", "N1", ""));
        testDocs.add(new NuDoctor("11", "任籽言", "新副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("12", "张青青", "主管护师", "N3", ""));
        testDocs.add(new NuDoctor("13", "张晓迪", "护师", "N5", ""));

        testDocs.add(new NuDoctor("1", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("2", "周小忠", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("3", "张青青", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("4", "张青青", "副主任护师", "N3", ""));
        testDocs.add(new NuDoctor("5", "郑慧", "主任护师", "N5", ""));
        testDocs.add(new NuDoctor("6", "张青青", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("7", "陈冬银", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("8", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("9", "张青青", "", "N5", ""));
        testDocs.add(new NuDoctor("10", "朱秀琼", "主管护师", "N1", ""));
        testDocs.add(new NuDoctor("11", "任籽言", "新副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("12", "张青青", "主管护师", "N3", ""));
        testDocs.add(new NuDoctor("13", "张晓迪", "护师", "N5", ""));
        testDocs.add(new NuDoctor("1", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("2", "周小忠", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("3", "张青青", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("4", "张青青", "副主任护师", "N3", ""));
        testDocs.add(new NuDoctor("5", "郑慧", "主任护师", "N5", ""));
        testDocs.add(new NuDoctor("6", "张青青", "副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("7", "陈冬银", "主管护师", "N2", ""));
        testDocs.add(new NuDoctor("8", "张青青", "主管护师", "N5", ""));
        testDocs.add(new NuDoctor("9", "张青青", "", "N5", ""));
        testDocs.add(new NuDoctor("10", "朱秀琼", "主管护师", "N1", ""));
        testDocs.add(new NuDoctor("11", "任籽言", "新副主任护师", "N5", ""));
        testDocs.add(new NuDoctor("12", "张青青", "主管护师", "N3", ""));
        testDocs.add(new NuDoctor("13", "张晓迪", "护师", "N5", ""));
        return testDocs;
    }


    private static List<DutyGroup> test1() {
        List<DutyGroup> groups = Lists.newArrayList();
        groups.add(new DutyGroup("1", "责任一组",
                testDocs.subList(0, 5), new String[]{"+1", "1", "2", "+2", "13",
                "14", "+15", "1", "2", "+2", "13",
                "14", "+15", "1", "2", "+2", "13",
                "+24", "+17", "25", "+15", "+24", "+17", "25"}));
        groups.add(new DutyGroup("2", "责任二组",
                testDocs.subList(3, 8), new String[]{"+1", "1", "2", "+2", "13",
                "14", "+15", "1", "2", "+2", "13",
                "14", "+15", "1", "2", "+2", "13",
                "+24", "+17", "25", "+15", "+24", "+17", "25"}));
        groups.add(new DutyGroup("3", "责任三组",
                testDocs.subList(3, 8), new String[]{"+1", "1", "2", "+2", "13",
                "+24", "+17", "25", "+15", "+24", "+17", "25"}));
        groups.add(new DutyGroup("4", "责任四组",
                testDocs.subList(3, 8), new String[]{"+1", "1", "2", "+2", "13",
                "+24", "+17", "25", "+15", "+24", "+17", "25"}));
        return groups;

    }

    private static NuDoctor test3() {
        NuDoctor doctor = new NuDoctor("1", "张青青", "主管护师", "N5", ""
                , "内一科病区", "女", "护士", "1989年2月9日",
                "2018年12月12日", "汉族", "本科");
        return doctor;
    }

    private static DutyGroup test4(String date) {
        DutyGroup dutyGroup = new DutyGroup("1", "责任一组",
                testDocs.subList(0, 8), null);
        dutyGroup.date = date;
        return dutyGroup;
    }


    private static List<Patient> test5() {
        List<Patient> patients = Lists.newArrayList();
        patients.add(new Patient(1, "向国祥", "男", "36岁", "李晓丽"));
        patients.add(new Patient(2, "梁家顺", "男", "50岁", "李晓丽"));
        patients.add(new Patient(3, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(4, "王子红", "女", "50岁", "王志超"));
        patients.add(new Patient(5, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(6, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(7, "王子红", "女", "50岁", "王志超"));
        patients.add(new Patient(8, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(9, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(7, "王子红", "女", "50岁", "王志超"));
        patients.add(new Patient(8, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(9, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(7, "王子红", "女", "50岁", "王志超"));
        patients.add(new Patient(8, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(9, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(7, "王子红", "女", "50岁", "王志超"));
        patients.add(new Patient(8, "张长宇", "男", "50岁", "李晓丽"));
        patients.add(new Patient(9, "张长宇", "男", "50岁", "李晓丽"));
        return patients;
    }

    private static List<ArrangePlan> test6() {
        List<ArrangePlan> list = Lists.newArrayList();
        list.add(new ArrangePlan("10"));
        list.add(new ArrangePlan("11"));
        list.add(new ArrangePlan("12"));
        return list;
    }
}
