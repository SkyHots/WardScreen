package com.cheerslife.pro_basemodel.viewmodel.nurse;

import android.annotation.TargetApi;
import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.annotation.RequiresApi;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.lib_common.viewmodel.AbsMutableLiveData;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItem;
import com.cheerslife.plat.pojos.own.nurse.P_NurseItemRecord;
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
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.TimeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

import io.realm.OrderedCollectionChangeSet;
import io.realm.OrderedRealmCollectionChangeListener;
import io.realm.RealmResults;
import io.realm.Sort;
import retrofit2.Call;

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
    }

    @Override
    public void dispose() {
    }

}
