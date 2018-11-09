package com.cheerslife.tv.pro_nursing.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.cloud.INurseClouder;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.tv.pro_nursing.cloud.NurseRespone;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.cheerslife.tv.pro_nursing.pojos.NurseSubItem;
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
    }

    @Override
    public void dispose() {
        if (mNurseItemCall != null)
            mNurseItemCall.cancel();
    }

    MutableLiveData<List<NurseItem>> mainData = null;

    public MutableLiveData<List<NurseItem>> getMainData() {
        if (mainData == null)
            mainData = new MutableLiveData<>();
        return mainData;
    }

    MutableLiveData<List<NurseSubItem>> unMainData = null;

    public MutableLiveData<List<NurseSubItem>> getUnMainData() {
        if (unMainData == null)
            unMainData = new MutableLiveData<>();
        return unMainData;
    }


    class NurseItemCallBack implements Callback<NurseRespone.NurseItemRes> {

        @Override
        public void onResponse(Call<NurseRespone.NurseItemRes> call, Response<NurseRespone.NurseItemRes> response) {
            Thread thread = Thread.currentThread();
            NurseRespone.NurseItemRes itemRes = response.body();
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

        }

        @Override
        public void onFailure(Call<NurseRespone.NurseItemRes> call, Throwable t) {

        }
    }

}
