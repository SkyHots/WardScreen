package com.cheerslife.tv.pro_nursing.viewmodel;

import android.app.Application;
import android.arch.lifecycle.AndroidViewModel;
import android.content.Context;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.cloud.INurseClouder;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.tv.pro_nursing.cloud.NurseRespone;
import com.cheerslife.tv.pro_nursing.pojos.NurseItem;
import com.google.common.collect.Lists;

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

    @Override
    public void init(Context cx, Object... params) {
        INurseClouder nurseClouder = NurseCloudService.getInstance();
        Call<NurseRespone.NurseItemRes> call = nurseClouder.findNurseItem(Plat.OFFICEID);
        call.enqueue(new NurseItemCallBack());
    }

    @Override
    public void dispose() {

    }

    class NurseItemCallBack implements Callback<NurseRespone.NurseItemRes> {

        @Override
        public void onResponse(Call<NurseRespone.NurseItemRes> call, Response<NurseRespone.NurseItemRes> response) {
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
            //副重要菜单栏
            if (unImportantShow.size() != 0) {
                Collections.sort(unImportantShow, new Comparator<NurseItem>() {
                    @Override
                    public int compare(NurseItem o1, NurseItem o2) {
                        return o1.DisplayOrder - o2.DisplayOrder;
                    }
                });
            }



        }

        @Override
        public void onFailure(Call<NurseRespone.NurseItemRes> call, Throwable t) {

        }
    }

}
