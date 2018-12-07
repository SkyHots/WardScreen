package com.cheerslife.tv.pro_nursing.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.cloud.INurseClouder;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.tv.pro_nursing.cloud.NurseRespone;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
import com.cheerslife.tv.pro_nursing.pojos.own.ChangeBed;
import com.cheerslife.tv.pro_nursing.pojos.own.DutyDoctor;
import com.cheerslife.tv.pro_nursing.pojos.own.Note;
import com.cheerslife.ui.pojos.UIConfig;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ResourcesUtils;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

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
        mNurseItemCall = nurseClouder.findNurseItem(Plat.OFFICEID);
        mNurseItemCall.enqueue(new NurseItemCallBack());
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " mNurseItemCall.enqueue " + mNurseItemCall);
        }

    }

    @Override
    public void dispose() {
        if (mNurseItemCall != null)
            mNurseItemCall.cancel();
        if (LogLevel.LOG3) {
            VLog.i("20181112", this + " mNurseItemCall.cancel() " + mNurseItemCall);
        }
    }

    /**
     * 护理主要项目
     **/
    private MutableLiveData<List<NurseItem>> mainData = new MutableLiveData<>();

    public MutableLiveData<List<NurseItem>> getMainData() {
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
            NurseRespone.NurseItemRes itemRes= null;
            String content = ResourcesUtils.raw2String(R.raw.nurse_response_1542245860668);
            try {
                itemRes = JsonUtils.json2Pojo(content, NurseRespone.NurseItemRes.class);
            } catch (Exception e) {
                e.printStackTrace();
            }

//            NurseRespone.NurseItemRes itemRes = response.body();
            List<NurseItem> itemList = itemRes.DATA;
            if (itemList == null || itemList.size() == 0)
                return;
            List<NurseItem> importantShow = Lists.newArrayList();
            List<NurseItem> unImportantShow = Lists.newArrayList();
            for (NurseItem item : itemList) {
                if (item.IsImportantShow)
                    importantShow.add(item);
                else
                    unImportantShow.add(item);
            }
            //主菜单标题栏
            if (importantShow.size() != 0) {
                Collections.sort(importantShow, new Comparator<NurseItem>() {
                    @Override
                    public int compare(NurseItem o1, NurseItem o2) {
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
            for (NurseItem item : unImportantShow) {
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
            NurseRespone.NurseItemRes itemRes= null;
            try {
                itemRes = JsonUtils.json2Pojo(content, NurseRespone.NurseItemRes.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
            List<NurseItem> itemList = itemRes.DATA;
            if (itemList == null || itemList.size() == 0)
                return;
            List<NurseItem> importantShow = Lists.newArrayList();
            List<NurseItem> unImportantShow = Lists.newArrayList();
            for (NurseItem item : itemList) {
                if (item.IsImportantShow)
                    importantShow.add(item);
                else
                    unImportantShow.add(item);
            }
            //主菜单标题栏
            if (importantShow.size() != 0) {
                Collections.sort(importantShow, new Comparator<NurseItem>() {
                    @Override
                    public int compare(NurseItem o1, NurseItem o2) {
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
            for (NurseItem item : unImportantShow) {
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
