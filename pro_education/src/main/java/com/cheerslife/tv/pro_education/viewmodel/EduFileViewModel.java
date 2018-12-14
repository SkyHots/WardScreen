package com.cheerslife.tv.pro_education.viewmodel;

import android.app.Application;
import android.arch.lifecycle.AndroidViewModel;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.support.annotation.NonNull;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.RootPlat;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.P_Doctor;
import com.cheerslife.plat.pojos.own.P_NurseEdu;
import com.cheerslife.tv.pro_education.pojos.own.EduFileItem;
import com.cheerslife.tv.pro_education.pojos.own.EducationItem;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.google.common.collect.Lists;

import java.util.LinkedList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmResults;
import io.realm.Sort;

/**
 * Author:rent
 * date:2018/11/15
 * des:
 */
public class EduFileViewModel extends AbsAndroidViewModel {
    private static String TAG = APPTAG.ROOTTAG + "EduFileViewModel";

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
                mainItems = EduFileItem.test();
                hotItems = EduFileItem.test1();
                getMainData().setValue(mainItems);
                getHotData().setValue(hotItems);
            }
        }, 3000);
    }

    public MutableLiveData<List<EducationItem>> itemMutableLiveData = new MutableLiveData<List<EducationItem>>() {
        RealmResults<P_NurseEdu> nurseEdusasd;

        @Override
        protected void onActive() {
            super.onActive();
            nurseEdusasd = Plat.getRealm().where(P_NurseEdu.class).equalTo("OfficeID", Plat.OFFICEID).
                    sort("BrowseTimes",Sort.DESCENDING).findAllAsync();
            nurseEdusasd.addChangeListener(p_nurseEdus -> {
                if (p_nurseEdus == null || p_nurseEdus.size() == 0) {
                    postValue(Lists.newArrayList());
                } else {
                    List<EducationItem> list = Lists.newArrayList();
                    long time = 0;
                    if (LogLevel.LOG2)
                        time = SystemClock.uptimeMillis();
                    for (P_NurseEdu edu : p_nurseEdus) {
                        EducationItem item = new EducationItem();
                        item.edu = edu;
                        String create = edu.getCreatedBy();
                        if (!StringUtils.isNullOrEmpty(create)) {
                            P_Doctor doctor = Plat.getRealm().where(P_Doctor.class).equalTo("DoctorID", create)
                                    .findFirst();
                            item.doctor = doctor;
                        }
                        list.add(item);
                    }
                    if (LogLevel.LOG2)
                        VLog.i(TAG, "数据库查询时间 " + (SystemClock.uptimeMillis() - time));
                    postValue(list);
                }
            });
        }

        @Override
        protected void onInactive() {
            super.onInactive();
            if (nurseEdusasd != null)
                nurseEdusasd.removeAllChangeListeners();
        }
    };

    /******************教育资料 监听器************w************************/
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


    private MutableLiveData<EduFileItem> showItms;

    public MutableLiveData<EduFileItem> getCurrentItem(String id) {
        if (showItms == null) {
            showItms = new MutableLiveData<>();
        }
        showItms.setValue(getById(id));
        return showItms;
    }

    /******************数据源获取************w网络+数据库+缓存************************/

    private List<EduFileItem> mainItems, hotItems;

    public EduFileItem getById(String id) {
        for (EduFileItem item : mainItems) {
            if (item.getID().equals(id))
                return item;
        }
        return null;
    }

    public EduFileItem getById2(String id) {
        for (EduFileItem item : hotItems) {
            if (item.getID().equals(id))
                return item;
        }
        return null;
    }
}
