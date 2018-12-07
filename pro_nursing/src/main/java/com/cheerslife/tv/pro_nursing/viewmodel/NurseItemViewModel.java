package com.cheerslife.tv.pro_nursing.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.LogLevel;
<<<<<<< HEAD
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
=======
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemSub;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.cloud.INurseClouder;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.tv.pro_nursing.cloud.NurseRespone;
<<<<<<< HEAD
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
=======
import com.cheerslife.tv.pro_nursing.pojos.NurseItem123;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.pojos.own.ChangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.DutyDoctor;
import com.cheerslife.tv.pro_nursing.pojos.own.Note;
<<<<<<< HEAD
import com.cheerslife.ui.pojos.UIConfig;
import com.cheerslife.utils.JsonUtils;
=======
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.StringUtils;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ResourcesUtils;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
<<<<<<< HEAD
import java.util.List;

=======
import java.util.LinkedList;
import java.util.List;

import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;
>>>>>>> 632b6609a0ece89372a566dd64fc726bf5f406d7
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Author:rent
 * date:2018/11/6
 * des:
 */
public class NurseItemViewModel extends AbsAndroidViewModel {
    public NurseItemViewModel(@NonNull Application application) {
        super(application);
    }

    Call<NurseRespone.NurseItemRes> mNurseItemCall;

    @Override
    public void init(Context cx, Object... params) {
        INurseClouder nurseClouder = NurseCloudService.getInstance();
//        mNurseItemCall = nurseClouder.findNurseItem(Plat.OFFICEID);
//        mNurseItemCall.enqueue(new NurseItemCallBack());
//        if (LogLevel.LOG3) {
//            VLog.i("20181112", this + " mNurseItemCall.enqueue " + mNurseItemCall);
//        }
    }

    @Override
    public void dispose() {
        if (mNurseItemCall != null)
            mNurseItemCall.cancel();
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " mNurseItemCall.cancel() " + mNurseItemCall);
        }
    }

    public MutableLiveData<NurseItem> getMainLiveData() {
        return MainLiveData;
    }

    private AbsMutableLiveData<NurseItem> MainLiveData = new AbsMutableLiveData<NurseItem>() {
        RealmResults<P_NurseItem> realmResults;
        NurseItem nurseItems;

        @Override
        protected void onActive() {
            super.onActive();
            realmResults = Plat.getRealm().where(P_NurseItem.class).equalTo("OfficeID", Plat.OFFICEID)
                    .sort("DisplayOrder", Sort.ASCENDING).findAllAsync();
            realmResults.addChangeListener(p_nurseItems -> {
                nurseItems = new NurseItem();
                if (p_nurseItems != null)
                    for (P_NurseItem item : p_nurseItems) {
//                        if (item != null && StringUtils.isNotBlank(item.getItemType())) {
//                            if ("体温提示".equals(item.getItemType())) {
//                                LinkedList<NurseItem.NurseItemInterface> list = Lists.newLinkedList();
//                                nurseItems.important_data.put(item, list);
//                                HttpRestCloudService.findConditionsItemSetByItemId(Plat.OFFICEID,
//                                        item.getItemID(), new com.cheerslife.interfaces.Callback<List<P_NurseTempItem>>() {
//                                            @Override
//                                            public void onSuccess(List<P_NurseTempItem> p_nurseTempItems) {
//                                                if (p_nurseTempItems != null)
//                                                    for (P_NurseTempItem tempItem : p_nurseTempItems) {
//                                                        HttpRestCloudService.findRecordsByConditionId(Plat.OFFICEID, tempItem.getFrequencyID(),
//                                                                new com.cheerslife.interfaces.Callback<List<P_NurseTempItemSub>>() {
//                                                                    @Override
//                                                                    public void onSuccess(List<P_NurseTempItemSub> p_nurseItems) {
//                                                                        tempItem.setNurseTempItemSubs(p_nurseItems);
//                                                                        produceTemp(tempItem, list);
//                                                                        postValue(nurseItems);
//                                                                    }
//
//                                                                    @Override
//                                                                    public void onFailure(Throwable t) {
//                                                                        if (LogLevel.LOG2)
//                                                                            VLog.i(t.getLocalizedMessage());
//                                                                    }
//                                                                });
//                                                    }
//                                            }
//
//                                            @Override
//                                            public void onFailure(Throwable t) {
//                                            }
//                                        });
//                            } else {
//                                produceGeneral(item);
//                            }
//                        }
                    }
                postValue(nurseItems);
            });

        }

        //一般数据
        private void produceGeneral(P_NurseItem item) {
            if (!item.isImportantShow()) {
                List<P_NurseItemSub> itemSubs = item.getPeriodItems();
                if (itemSubs != null) {
                    NurseItem.NurseItemContent itemContent = produceNurseItemContent(itemSubs.get(0));
                    if (itemContent != null) {
                        itemContent.p_nurseItem = item;
                        nurseItems.unimportant_data.add(itemContent);
                    }

                }
            } else {
                List<P_NurseItemSub> itemSubs = item.getPeriodItems();
                LinkedList<NurseItem.NurseItemInterface> itemContentList = Lists.newLinkedList();
                if (itemSubs != null) {
                    for (P_NurseItemSub sub : itemSubs) {
                        NurseItem.NurseItemContent itemContent = produceNurseItemContent(sub);
                        if (itemContent != null)
                            itemContentList.add(itemContent);
                    }
                    itemContentList.sort((o1, o2) -> {
                        if (((NurseItem.NurseItemContent) o1).p_nurseItemSub.getOrder() > ((NurseItem.NurseItemContent) o2).p_nurseItemSub.getOrder()) {
                            return 1;
                        } else {
                            return -1;
                        }
                    });
                }
                nurseItems.important_data.put(item, itemContentList);
            }
        }


        private void produceTemp(P_NurseTempItem item, LinkedList<NurseItem.NurseItemInterface> list) {
            List<P_NurseTempItemSub> itemConditions = item.getNurseTempItemSubs();
            if (itemConditions != null) {
                NurseItem.NurseTempItemContent itemContent = new NurseItem.NurseTempItemContent();
                itemContent.p_nurseTempItem = item;
                for (P_NurseTempItemSub tempItemCondition : itemConditions) {
                    itemContent.p_nurseTempItemConditions.add(tempItemCondition);
                    P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("InHosID", tempItemCondition.getInHosID())
                            .equalTo("InHosTimes", tempItemCondition.getInHosTimes())
                            .equalTo("OfficeID", Plat.OFFICEID).findFirst();
                    itemContent.p_patients.add(patient);
                }
                P_BedSort.sortByPBed(itemContent.p_patients);
                list.add(itemContent);
            }

        }

        private NurseItem.NurseItemContent produceNurseItemContent(P_NurseItemSub p_nurseItemSub) {
            if (p_nurseItemSub != null && p_nurseItemSub.getPeriodID() != null) {
                NurseItem.NurseItemContent itemContent = new NurseItem.NurseItemContent();
                itemContent.p_nurseItemSub = p_nurseItemSub;
                List<P_NurseItemRecord> p_nurseItemRecords = Plat.getRealm().where(P_NurseItemRecord.class).equalTo("OfficeID", Plat.OFFICEID)
                        .equalTo("PeriodID", p_nurseItemSub.getPeriodID()).findAll();
                if (p_nurseItemRecords != null) {
                    if (itemContent.p_nurseItemRecords == null)
                        itemContent.p_nurseItemRecords = Lists.newLinkedList();
                    if (itemContent.p_patients == null)
                        itemContent.p_patients = Lists.newLinkedList();
                    for (P_NurseItemRecord itemRecord : p_nurseItemRecords) {
                        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("InHosID", itemRecord.getInHosId())
                                .equalTo("InHosTimes", itemRecord.getInHosTimes())
                                .equalTo("OfficeID", itemRecord.getOfficeID()).findFirst();
                        if (patient != null)
                            itemContent.p_patients.add(patient);
                    }
                    P_BedSort.sortByPBed(itemContent.p_patients);
                }
//                nurseItem.unimportant_data.add(itemContent);
                return itemContent;
            }
            return null;
        }

        //体温数据
        private void produceTemp(P_NurseItem nurseItem) {

        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (realmResults != null)
                realmResults.removeAllChangeListeners();
        }
    };


    /**
     * 护理主要项目
     **/
    private MutableLiveData<List<NurseItem123>> mainData = new MutableLiveData<>();

    public MutableLiveData<List<NurseItem123>> getMainData() {
        if (mainData == null)
            mainData = new MutableLiveData<>();
        return mainData;
    }

    /**
     * 护理f非主要项目
     **/
    private MutableLiveData<List<NurseSubItem>> unMainData = null;

    public MutableLiveData<List<NurseSubItem>> getUnMainData() {
        if (unMainData == null)
            unMainData = new MutableLiveData<>();
        return unMainData;
    }

    /**
     * 值班医生
     **/
    private MutableLiveData<List<DutyDoctor>> dutyDoctor = new MutableLiveData<>();

    public MutableLiveData<List<DutyDoctor>> getDutyDoctor() {
        if (dutyDoctor == null) {
            dutyDoctor = new MutableLiveData<>();
        }
        return dutyDoctor;
    }

    /**
     * 换床
     **/
    private MutableLiveData<List<ChangeBed>> changeBed;

    public MutableLiveData<List<ChangeBed>> getChangeBed() {
        if (changeBed == null) {
            changeBed = new MutableLiveData<>();
        }
        return changeBed;
    }

    /**
     * 便签
     **/
    private MutableLiveData<List<Note>> note;

    public MutableLiveData<List<Note>> getNote() {
        if (note == null) {
            note = new MutableLiveData<>();
        }
        return note;
    }

    class NurseItemCallBack implements Callback<NurseRespone.NurseItemRes> {

        @Override
        public void onResponse(Call<NurseRespone.NurseItemRes> call, Response<NurseRespone.NurseItemRes> response) {
            if (LogLevel.LOG3) {
                VLog.i("20181112", " onResponse " + NurseItemViewModel.this);
            }
            NurseRespone.NurseItemRes itemRes = null;
            String content = ResourcesUtils.raw2String(R.raw.nurse_response_1542245860668);
            try {
                itemRes = JsonUtils.json2Pojo(content, NurseRespone.NurseItemRes.class);
            } catch (Exception e) {
                e.printStackTrace();
            }

//            NurseRespone.NurseItemRes itemRes = response.body();
            List<NurseItem123> itemList = itemRes.DATA;
            if (itemList == null || itemList.size() == 0)
                return;
            List<NurseItem123> importantShow = Lists.newArrayList();
            List<NurseItem123> unImportantShow = Lists.newArrayList();
            for (NurseItem123 item : itemList) {
                if (item.IsImportantShow)
                    importantShow.add(item);
                else
                    unImportantShow.add(item);
            }
            //主菜单标题栏
            if (importantShow.size() != 0) {
                Collections.sort(importantShow, new Comparator<NurseItem123>() {
                    @Override
                    public int compare(NurseItem123 o1, NurseItem123 o2) {
                        return o1.DisplayOrder - o2.DisplayOrder;
                    }
                });
            }

            getMainData().setValue(importantShow != null ? importantShow : new ArrayList<>());


            //副重要菜单栏
//            if (unImportantShow.size() != 0) {
//                Collections.sort(unImportantShow, new Comparator<NurseItem>() {
//                    @Override
//                    public int compare(NurseItem o1, NurseItem o2) {
//                        return o1.DisplayOrder - o2.DisplayOrder;
//                    }
//                });
//            }
            List<NurseSubItem> lists = Lists.newArrayList();
            for (NurseItem123 item : unImportantShow) {
                List<NurseSubItem> items = item.getPeriodItems();
                if (items != null) {
                    for (NurseSubItem item1 : items)
                        Collections.addAll(lists, item1);
                }

            }

            getUnMainData().setValue(lists != null ? lists : Lists.newArrayList());


            test();

        }

        @Override
        public void onFailure(Call<NurseRespone.NurseItemRes> call, Throwable t) {
            String content = ResourcesUtils.raw2String(R.raw.nurse_response_1542245860668);
            NurseRespone.NurseItemRes itemRes = null;
            try {
                itemRes = JsonUtils.json2Pojo(content, NurseRespone.NurseItemRes.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
            List<NurseItem123> itemList = itemRes.DATA;
            if (itemList == null || itemList.size() == 0)
                return;
            List<NurseItem123> importantShow = Lists.newArrayList();
            List<NurseItem123> unImportantShow = Lists.newArrayList();
            for (NurseItem123 item : itemList) {
                if (item.IsImportantShow)
                    importantShow.add(item);
                else
                    unImportantShow.add(item);
            }
            //主菜单标题栏
            if (importantShow.size() != 0) {
                Collections.sort(importantShow, new Comparator<NurseItem123>() {
                    @Override
                    public int compare(NurseItem123 o1, NurseItem123 o2) {
                        return o1.DisplayOrder - o2.DisplayOrder;
                    }
                });
            }

            getMainData().setValue(importantShow != null ? importantShow : new ArrayList<>());


            //副重要菜单栏
//            if (unImportantShow.size() != 0) {
//                Collections.sort(unImportantShow, new Comparator<NurseItem>() {
//                    @Override
//                    public int compare(NurseItem o1, NurseItem o2) {
//                        return o1.DisplayOrder - o2.DisplayOrder;
//                    }
//                });
//            }
            List<NurseSubItem> lists = Lists.newArrayList();
            for (NurseItem123 item : unImportantShow) {
                List<NurseSubItem> items = item.getPeriodItems();
                if (items != null) {
                    for (NurseSubItem item1 : items)
                        Collections.addAll(lists, item1);
                }

            }

            getUnMainData().setValue(lists != null ? lists : Lists.newArrayList());
            test();
        }
    }

    void test() {
        //测试工作
        dutyDoctor.setValue(DutyDoctor.test());
        changeBed.setValue(ChangeBed.test());
        note.setValue(Note.test());
    }

}
