package com.cheerslife.plat;

import android.app.Application;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.widget.EditText;

import com.cheerslife.LogLevel;
import com.cheerslife.RootPlat;
import com.cheerslife.plat.dao.Test;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ToastUtils;

import java.io.File;

import io.realm.Realm;
import io.realm.RealmChangeListener;
import io.realm.RealmConfiguration;
import io.realm.RealmQuery;
import io.realm.RealmResults;


/**
 * Author:rent
 * date:2018/11/5
 * des:
 */
public abstract class Plat extends RootPlat {
    //写入系统参数项
    public static Handler handler = null;
    static public RestfulService restfulService;
    static public String HOSNAME;//医院名称
    static public String OFFICEID;//科室ID
    static public String OFFICENAME;//科室名称
    public static String DEFAULT_HOST;//科室IP
    public static short DEFAULT_PORT;//HTTP端口号
    public final static short RES_DEFAULT_PORT = 802;
    public static boolean IsLockScreen = false; //是否锁屏状态
    public static boolean IsScreenSave = false; //是否屏保状态
    public static boolean IsSecondPage = false;//是否二级页面
    public static boolean IsAfterTouchDown = true;//是否距离最后一次触摸10秒
    public static boolean IsContextInit = false;
    public static long INIT_TIME;//APP首次启动时间
    public static boolean SYNC_TIME = false;//同步时间OK？
    public static boolean ISPERMISSION = false;//权限是否打开


    public static class BuildConfig {//系统读取配置参数项
        public final static String INIT_TAG = "INIT_TAG";//启动tag标志
        public final static int HTTP_TIMEOUT = 15 * 1000;//http超时 40s
        public final static int SCREEN_LOCK = 30 * 60 * 1000;//锁屏时间30分钟
        public final static short POLLING = 2 * 1000;//2秒心跳
        public final static short AFTERTOUCHTIME = 10 * 1000;//是否已经超过10秒没触摸
        public final static String LOGFILE_PATH = Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator).concat("_LOGV")
                .concat(File.separator);
    }

    static public void init(Application app) {
        if (Plat.handler == null)
            handler = new Handler(Looper.getMainLooper());
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(app);
        HOSNAME = prefs.getString("HOSNAME", "");
        OFFICEID = prefs.getString("OFFICEID", "");
        OFFICENAME = prefs.getString("OFFICENAME", "");
        DEFAULT_HOST = prefs.getString("DEFAULT_HOST", "");
        DEFAULT_PORT = (short) prefs.getInt("DEFAULT_PORT", 0);
        ServerOpt.set(DEFAULT_HOST, DEFAULT_PORT);
        iconTypeFace = Typeface.createFromAsset(app.getAssets(), "fonts/icomoon.ttf");
        ContextIniter.init(app);

//        ServerOpt.set(DEFAULT_HOST, DEFAULT_PORT);
        RestfulService.getInstance().setDefaultHost(
                ServerOpt.getRestfulBaseUrl());
        Plat.restfulService = RestfulService.getInstance();
        IsContextInit = true;
    }

    public static Realm getRealm() {
        if (mRealm == null) {
            synchronized (Plat.class) {
                if (mRealm == null)
                    mRealm = Realm.getDefaultInstance();
            }
        }
        return mRealm;
    }

    private static Realm mRealm;

    static public void dispose() {
        if (mRealm != null) {
            mRealm.removeAllChangeListeners();
            mRealm.close();
        }
    }

}
