package com.cheerslife.tv.pro_nursedoc.viewmodel;

import android.app.Application;
import android.arch.lifecycle.MutableLiveData;
import android.content.Context;
import android.os.Looper;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.pojos.NuDoctor;
import com.cheerslife.lib_common.viewmodel.AbsAndroidViewModel;
import com.cheerslife.tv.pro_nursedoc.pojos.DutyGroup;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.logging.Handler;

public class NuDocViewModel extends AbsAndroidViewModel {
    public NuDocViewModel(@NonNull Application application) {
        super(application);
    }

    @Override
    public void dispose() {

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


}
