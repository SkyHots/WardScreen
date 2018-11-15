package com.cheerslife.tv.pro_education.viewmodel;

import android.app.Application;
import android.arch.lifecycle.AndroidViewModel;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.tv.pro_education.pojos.own.EduFileItem;

import java.util.List;

/**
 * Author:rent
 * date:2018/11/15
 * des:
 */
public class EduFileViewModel extends AbsAndroidViewModel {

    public EduFileViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {

    }

    @Override
    public void init(Context cx, Object... params) {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                mainData.setValue(EduFileItem.test());
                hotData.setValue(EduFileItem.test1());
            }
        }, 4000);
    }

    /**
     * 教育资料
     **/
    private MutableLiveData<List<EduFileItem>> mainData = new MutableLiveData<>();

    public MutableLiveData<List<EduFileItem>> getMainData() {
        if (mainData == null) {
            mainData = new MutableLiveData<>();
        }
        return mainData;
    }

    private MutableLiveData<List<EduFileItem>> hotData = new MutableLiveData<>();

    public MutableLiveData<List<EduFileItem>> getHotData() {
        if (hotData == null) {
            hotData = new MutableLiveData<>();
        }
        return hotData;
    }


}
