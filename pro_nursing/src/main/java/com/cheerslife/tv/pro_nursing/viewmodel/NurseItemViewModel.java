package com.cheerslife.tv.pro_nursing.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.graphics.Paint;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.EditText;
import android.widget.NumberPicker;

import com.cheerslife.LogLevel;
import com.cheerslife.interfaces.VoidCallback;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.utils.P_BedSort;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecordDetail;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemSub;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseTempItemCondition;
import com.cheerslife.plat.pojos.own.nurse.P_RemindData;
import com.cheerslife.plat.pojos.own.other.P_BedExchange;
import com.cheerslife.plat.pojos.own.other.P_DoctorDuty;
import com.cheerslife.plat.pojos.own.other.P_Note;
import com.cheerslife.plat.pojos.own.other.P_Receipt;
import com.cheerslife.plat.pojos.own.other.P_TelPhone;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
import com.cheerslife.plat.pojos.own.place.P_Bed;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.cloud.INurseClouder;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.tv.pro_nursing.cloud.NurseRespone;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem123;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.pojos.own.BedPatient;
import com.cheerslife.tv.pro_nursing.pojos.own.ChangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.DutyDoctor;
import com.cheerslife.tv.pro_nursing.pojos.own.ExchangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.Note;
import com.cheerslife.tv.pro_nursing.pojos.own.NurseItem;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ResourcesUtils;
import com.cheerslife.utils.api.TimeUtils;
import com.cheerslife.utils.api.ToastUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.xml.transform.stream.StreamResult;

import io.reactivex.Observable;
import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmObject;
import io.realm.RealmResults;
import io.realm.Sort;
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
    }

    @Override
    public void dispose() {
        if (mNurseItemCall != null)
            mNurseItemCall.cancel();
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " mNurseItemCall.cancel() " + mNurseItemCall);
        }
    }

    public List<BedPatient> getAllBedPatient() {
        List<BedPatient> data = Lists.newLinkedList();
        List<P_Bed> beds = Plat.getRealm().where(P_Bed.class).equalTo("OfficeID", Plat.OFFICEID)
                .sort("Order", Sort.ASCENDING)
                .equalTo("isNew", true).findAll();
        for (P_Bed bed : beds) {
            BedPatient bedPatient = new BedPatient();
            bedPatient.bed = bed;
            bedPatient.init(null);
            data.add(bedPatient);
        }
        return data;
    }

    /**
     * 护理主要项目
     **/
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
                    .equalTo("isNew", true)
                    .sort("DisplayOrder", Sort.ASCENDING).findAllAsync();
            realmResults.addChangeListener(p_nurseItems -> {
                nurseItems = new NurseItem();
                Plat.getRealm().executeTransactionAsync(realm -> {
                    HttpRestCloudService.doFalseAllRealm(realm, P_NurseTempItem.class);
                    HttpRestCloudService.doFalseAllRealm(realm, P_NurseTempItemCondition.class);
                }, () -> {
                    if (LogLevel.LOG3)
                        LogFile.saveLog("删除P_NurseTempItem，P_NurseTempItemCondition 数据源false成功", false);
                }, error -> {
                    if (LogLevel.LOG3)
                        LogFile.saveLog("删除P_NurseTempItem，P_NurseTempItemCondition 数据源false失败", false);
                });
                if (p_nurseItems != null && p_nurseItems.size() > 0) {
                    for (P_NurseItem item : p_nurseItems) {
                        if (item != null
                                && StringUtils.isNotBlank(item.getItemType()) && !"自定义提示".equals(item.getItemType())) {
                            if ("体温提示".equals(item.getItemType())) {
                                TreeSet<NurseItem.NurseItemInterface> list = Sets.newTreeSet((o1, o2) -> {
                                    if (o1.getOrder() - o2.getOrder() > 0)
                                        return 1;
                                    else
                                        return -1;

                                });
                                nurseItems.important_data.put(item, list);
                                HttpRestCloudService.findConditionsItemSetByItemId(Plat.OFFICEID,
                                        item.getItemID(), new com.cheerslife.interfaces.Callback<List<P_NurseTempItem>>() {
                                            @Override
                                            public void onSuccess(List<P_NurseTempItem> p_nurseTempItems) {
                                                if (p_nurseTempItems != null) {
                                                    p_nurseTempItems.sort(Comparator.comparingInt(P_NurseTempItem::getDisplayOrder));
                                                    for (P_NurseTempItem tempItem : p_nurseTempItems) {
                                                        HttpRestCloudService.findRecordsByConditionId(Plat.OFFICEID, tempItem.getFrequencyID(), new com.cheerslife.interfaces.Callback<List<P_NurseTempItemCondition>>() {
                                                            @Override
                                                            public void onSuccess(List<P_NurseTempItemCondition> p_nurseTempItemConditions) {
                                                                NurseItem.NurseTempItemContent itemContent = new NurseItem.NurseTempItemContent();
                                                                itemContent.p_nurseTempItem = tempItem;
                                                                list.add(itemContent);
                                                                if (p_nurseTempItemConditions != null) {
                                                                    for (P_NurseTempItemCondition tempItemCondition : p_nurseTempItemConditions) {
                                                                        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("InHosID", tempItemCondition.getInHosID())
                                                                                .equalTo("InHosTimes", tempItemCondition.getInHosTimes())
                                                                                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                                                                        if (patient != null) {
                                                                            itemContent.p_patients.add(patient);
                                                                        }

                                                                    }
                                                                }
                                                            }

                                                            @Override
                                                            public void onFailure(Throwable t) {
                                                                NurseItem.NurseTempItemContent itemContent = new NurseItem.NurseTempItemContent();
                                                                itemContent.p_nurseTempItem = tempItem;
                                                                list.add(itemContent);
                                                            }
                                                        });
                                                    }
                                                }
                                                postValue(nurseItems);
                                            }

                                            @Override
                                            public void onFailure(Throwable t) {
                                            }
                                        });
                            } else {
                                produceGeneral(item);
                            }
                        }
                    }
                }
                postValue(nurseItems);
            });

        }

        //一般数据
        private void produceGeneral(P_NurseItem item) {
            if (!item.isImportantShow()) {
                List<P_NurseItemSub> itemSubs = item.getPeriodItems();
                if (itemSubs != null && itemSubs.size() > 0) {
                    NurseItem.NurseItemContent itemContent = produceNurseItemContent(itemSubs.get(0));
                    if (itemContent != null) {
                        itemContent.p_nurseItem = item;
                        nurseItems.unimportant_data.add(itemContent);
                    }

                }
            } else {
                List<P_NurseItemSub> itemSubs = item.getPeriodItems();
                TreeSet<NurseItem.NurseItemInterface> itemContentList = Sets.newTreeSet((o1, o2) -> {
                    if (o1.getOrder() - o2.getOrder() > 0)
                        return 1;
                    else
                        return -1;

                });

                if (itemSubs != null) {
                    for (P_NurseItemSub sub : itemSubs) {
                        NurseItem.NurseItemContent itemContent = produceNurseItemContent(sub);
                        if (itemContent != null) {
                            itemContent.p_nurseItem = item;
                            itemContentList.add(itemContent);
                        }

                    }
                }
                nurseItems.important_data.put(item, itemContentList);
            }
        }


        private void produceTemp(P_NurseTempItem item, LinkedList<NurseItem.NurseItemInterface> list) {


        }

        private NurseItem.NurseItemContent produceNurseItemContent(P_NurseItemSub p_nurseItemSub) {
            if (p_nurseItemSub != null && p_nurseItemSub.getPeriodID() != null) {
                NurseItem.NurseItemContent itemContent = new NurseItem.NurseItemContent();
                itemContent.p_nurseItemSub = p_nurseItemSub;
                List<P_NurseItemRecord> p_nurseItemRecords = null;
                if ("消息提示".equals(p_nurseItemSub.getOwners().get(0).getItemType()))
                    p_nurseItemRecords = Plat.getRealm().where(P_NurseItemRecord.class).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("PeriodID", p_nurseItemSub.getPeriodID()).equalTo("ItemID", p_nurseItemSub.getItemID())
                            .equalTo("isNew", true).findAll();
                else
                    p_nurseItemRecords = Plat.getRealm().where(P_NurseItemRecord.class).equalTo("OfficeID", Plat.OFFICEID)
                            .equalTo("ItemID", p_nurseItemSub.getItemID())
                            .equalTo("PeriodID", p_nurseItemSub.getPeriodID()).equalTo("isNew", true).findAll();

                if (p_nurseItemRecords != null) {
                    if (itemContent.p_nurseItemRecords == null)
                        itemContent.p_nurseItemRecords = Lists.newLinkedList();
                    itemContent.p_nurseItemRecords.clear();
                    itemContent.p_nurseItemRecords.addAll(p_nurseItemRecords);
                    if (itemContent.p_patients == null)
                        itemContent.p_patients = Lists.newLinkedList();
                    itemContent.p_patients.clear();
                    for (P_NurseItemRecord itemRecord : p_nurseItemRecords) {
                        if ("消息提示".equals(p_nurseItemSub.getOwners().get(0).getItemType())) {
                            P_Patient patient = new P_Patient();
                            patient.setBedNO(itemRecord.getBedID());
                            itemContent.p_patients.add(patient);
                        } else {
                            P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("InHosID", itemRecord.getInHosId())
                                    .equalTo("InHosTimes", itemRecord.getInHosTimes())
                                    .equalTo("OfficeID", itemRecord.getOfficeID()).equalTo("isNew", true).findFirst();
                            if (patient != null)
                                itemContent.p_patients.add(patient);
                        }
                    }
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
     * 值班医生
     **/
    public AbsMutableLiveData<List<P_DoctorDuty>> dutyDoctor = new AbsMutableLiveData<List<P_DoctorDuty>>() {
        RealmResults<P_DoctorDuty> doctorDuties;

        @Override
        protected void onActive() {
            super.onActive();
            doctorDuties = Plat.getRealm().where(P_DoctorDuty.class).equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAllAsync();
            doctorDuties.addChangeListener(new OrderedRealmCollectionChangeListener<RealmResults<P_DoctorDuty>>() {
                @Override
                public void onChange(RealmResults<P_DoctorDuty> p_doctorDuties, OrderedCollectionChangeSet changeSet) {
                    if (p_doctorDuties != null) {

                        postValue(p_doctorDuties);
                    }

                }
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (doctorDuties != null)
                doctorDuties.removeAllChangeListeners();
        }
    };

    /**
     * 换床
     **/
    public AbsMutableLiveData<List<ExchangeBed>> changeBed = new AbsMutableLiveData<List<ExchangeBed>>() {
        RealmResults<P_BedExchange> exchanges;

        @Override
        protected void onActive() {
            super.onActive();
            exchanges = Plat.getRealm().where(P_BedExchange.class).equalTo("isNew", true).findAllAsync();
            exchanges.addChangeListener(p_bedExchanges -> {
                List<ExchangeBed> list = Lists.newLinkedList();
                if (p_bedExchanges != null) {
                    for (P_BedExchange bedExchange : p_bedExchanges) {
                        ExchangeBed exchange = new ExchangeBed();
                        exchange.bedExchange = bedExchange;
                        P_Bed bed_Old = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", bedExchange.getOldBedID())
                                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                        P_Bed bed_New = Plat.getRealm().where(P_Bed.class).equalTo("BedNo", bedExchange.getNewBedID())
                                .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findFirst();
                        exchange.newBed = bed_New;
                        exchange.oldBed = bed_Old;
                        list.add(exchange);
                    }
                }
                postValue(list);
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (exchanges != null)
                exchanges.removeAllChangeListeners();
        }
    };

    public void addBed(String oldBed, String newBed, com.cheerslife.interfaces.Callback callback) {
        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", newBed).equalTo("isNew", true)
                .equalTo("OfficeID", Plat.OFFICEID).findFirst();
        RCRequest.BedExchangeRequest request;
        if (patient != null)
            request = new RCRequest.BedExchangeRequest(oldBed, newBed, patient.getInHosID(),
                    patient.getInHosTimes(), patient.getPatientName());
        else
            request = new RCRequest.BedExchangeRequest(oldBed, newBed);
        try {
            HttpRestCloudService.InsertTransBedRecord(request, callback);
        } catch (Exception e) {
            callback.onFailure(null);
        }
    }

    public void addBed(P_BedExchange exchange, String oldBed, String newBed, com.cheerslife.interfaces.Callback callback) {

        RCRequest.BedExchangeRequest request = new RCRequest.BedExchangeRequest(oldBed, newBed);
        request.setDate(exchange);
        request.officeID = Plat.OFFICEID;
        try {
            HttpRestCloudService.InsertTransBedRecord(request, callback);
        } catch (Exception e) {
            callback.onFailure(null);
        }
    }

    public void delBed(String tranId, com.cheerslife.interfaces.Callback callback) {
        RCRequest.BedExchangeRequest request = new RCRequest.BedExchangeRequest(tranId);
        try {
            HttpRestCloudService.DeleteTransBedRecord(request, callback);
        } catch (Exception e) {
            callback.onFailure(null);
        }
    }


    /**
     * 便签
     **/
    public AbsMutableLiveData<List<P_Note>> noteLiveData = new AbsMutableLiveData<List<P_Note>>() {
        RealmResults<P_Note> p_notes;

        @Override
        protected void onActive() {
            super.onActive();
            p_notes = Plat.getRealm().where(P_Note.class).equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAllAsync();
            p_notes.addChangeListener(this::postValue);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (p_notes != null)
                p_notes.removeAllChangeListeners();
        }
    };

    /**
     * 借出物
     **/
    public AbsMutableLiveData<List<P_Receipt>> receiptLiveData = new AbsMutableLiveData<List<P_Receipt>>() {
        RealmResults<P_Receipt> receipts;

        @Override
        protected void onActive() {
            super.onActive();
            receipts = Plat.getRealm().where(P_Receipt.class).equalTo("OfficeID", Plat.OFFICEID)
                    .equalTo("isNew", true).equalTo("LendType", "借出")
                    .sort("LendDate", Sort.DESCENDING).findAllAsync();
            receipts.addChangeListener(this::postValue);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (receipts != null)
                receipts.removeAllChangeListeners();
        }
    };

    /**
     * 电话簿
     */
    public AbsMutableLiveData<List<P_TelPhone>> telphoneLiveData = new AbsMutableLiveData<List<P_TelPhone>>() {
        RealmResults<P_TelPhone> telPhones;

        @Override
        protected void onActive() {
            telPhones = Plat.getRealm().where(P_TelPhone.class)
                    .equalTo("OfficeID", Plat.OFFICEID).equalTo("isNew", true).findAllAsync();
            telPhones.addChangeListener(this::postValue);
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (telPhones != null)
                telPhones.removeAllChangeListeners();
        }
    };

    public void addNote(String content, com.cheerslife.interfaces.Callback callback) {
        P_Note note = new P_Note();
        note.setOfficeID(Plat.OFFICEID);
        note.setMemoContent(content);
        note.setFontSize((short) 18);
        note.setMemoID("");
        note.setMemoType("1");
        note.setStartTime(new Date());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            note.setEndTime(sdf.parse("2049-12-12"));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        HttpRestCloudService.insertMemorandum(note, callback);
    }


    public void updateNote(P_Note note, com.cheerslife.interfaces.Callback callback) {
        HttpRestCloudService.updateMemorandum(note, callback);
    }

    public void delNote(String entityId, com.cheerslife.interfaces.Callback callback) {
        HttpRestCloudService.deleteMemorandum(entityId, callback);
    }


    public void addReceipt(String BedID, String LendName, com.cheerslife.interfaces.Callback callback) {
        P_Receipt receipt = new P_Receipt();
        receipt.setOfficeID(Plat.OFFICEID);
        receipt.setBedID(BedID);
        receipt.setLendName(LendName);
        receipt.setLendDate(new Date());
        receipt.setLendType("借出");
        receipt.setCreateTime(new Date());
        HttpRestCloudService.InsertReceiptRecord(receipt, callback);
    }

    public void delReceipt(String recepitId, com.cheerslife.interfaces.Callback callback) {
        P_Receipt receipt = new P_Receipt();
        receipt.setOfficeID(Plat.OFFICEID);
        receipt.setReceiptID(recepitId);
        HttpRestCloudService.UpdateReceiptRecord(receipt, callback);
    }


    /**
     * 保存定时提醒数据
     */
    public void addRemindData(String inHosId, short inHosTimes, String itemId, String periodId,
                              Date TimeRecord, String TimeRange, com.cheerslife.interfaces.Callback<List<P_RemindData>> callback) {
        RCRequest.NurseRemindData remindData = new RCRequest.NurseRemindData();
        remindData.remindData.setInHosID(inHosId);
        remindData.remindData.setOfficeID(Plat.OFFICEID);
        remindData.remindData.setInHosTimes(inHosTimes);
        remindData.remindData.setItemID(itemId);
        remindData.remindData.setPeriodID(periodId);
        remindData.remindData.setTimeRecord(TimeRecord);
        remindData.remindData.setTimeRange(TimeRange);
        HttpRestCloudService.InsertReturnExeID(remindData, new com.cheerslife.interfaces.Callback() {
            @Override
            public void onSuccess(Object o) {
                HttpRestCloudService.getNurseItemExeRecordListByOfficeID(new RCRequest(Plat.OFFICEID), new com.cheerslife.interfaces.Callback<List<P_RemindData>>() {
                    @Override
                    public void onSuccess(List<P_RemindData> p_remindData) {
                        if (p_remindData == null) {
                            callback.onFailure(null);
                            return;
                        }
                        List<P_RemindData> list = p_remindData.stream().filter(p -> p.getInHosID().equals(inHosId) && p.getInHosTimes() == inHosTimes
                                && Plat.OFFICEID.equals(p.getOfficeID()) && p.getPeriodID().equals(periodId)
                                && p.getItemID().equals(itemId) && p.getTimeRecord().getTime() > TimeUtils.getNowTime()).sorted((o1, o2) -> {
                            if (o1.getTimeRecord().getTime() > o2.getTimeRecord().getTime()) {
                                return 1;
                            }
                            return -1;
                        }).collect(Collectors.toList());
                        if (list == null || list.size() <= 0) {
                            callback.onFailure(null);
                            return;
                        }
                        callback.onSuccess(list);
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        callback.onFailure(t);
                    }
                });
            }

            @Override
            public void onFailure(Throwable t) {
                callback.onFailure(t);
            }
        });
    }

    /**
     * 删除定时提醒数据
     */
    public void deleteRemindData(String excId, String inHosId, short inHosTimes, String itemId, String periodId, com.cheerslife.interfaces.Callback callback) {
        HttpRestCloudService.DeleteExeTime(excId, new com.cheerslife.interfaces.Callback() {
            @Override
            public void onSuccess(Object o) {
                HttpRestCloudService.getNurseItemExeRecordListByOfficeID(new RCRequest(Plat.OFFICEID), new com.cheerslife.interfaces.Callback<List<P_RemindData>>() {
                    @Override
                    public void onSuccess(List<P_RemindData> p_remindData) {
                        List<P_RemindData> list = p_remindData.stream().filter(p -> p.getInHosID().equals(inHosId) && p.getInHosTimes() == inHosTimes
                                && Plat.OFFICEID.equals(p.getOfficeID()) && p.getPeriodID().equals(periodId)
                                && p.getItemID().equals(itemId) && p.getTimeRecord().getTime() > TimeUtils.getNowTime()).sorted((o1, o2) -> {
                            if (o1.getTimeRecord().getTime() > o2.getTimeRecord().getTime()) {
                                return 1;
                            }
                            return -1;
                        }).collect(Collectors.toList());
                        if (list == null)
                            list = Lists.newLinkedList();
                        callback.onSuccess(list);
                    }

                    @Override
                    public void onFailure(Throwable t) {
                        callback.onFailure(t);
                    }
                });
            }

            @Override
            public void onFailure(Throwable t) {
                callback.onFailure(t);
            }
        });
    }
}
