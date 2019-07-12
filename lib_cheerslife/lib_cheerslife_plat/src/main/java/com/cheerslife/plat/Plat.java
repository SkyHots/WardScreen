package com.cheerslife.plat;

import android.app.Application;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Xml;
import android.widget.EditText;
import android.widget.TextView;

import com.cheerslife.LogLevel;
import com.cheerslife.RootPlat;
import com.cheerslife.plat.dao.Test;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.service.RestfulService;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.cheerslife.utils.api.ToastUtils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import io.realm.Realm;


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
    public static String WARDNAME;//病房名称
    public static String WARDID;//病房ID
    public static String BEDNO;//病床号
    public static String HISBEDNO;
    public static int DEFAULT_PORT;//HTTP端口号
    public static int RES_DEFAULT_PORT = 802;
    public static String RES_DEFAULT_PATH = "";
    public static boolean IsSecondPage = false;//是否二级页面
    public static boolean IsContextInit = false;
    public static long INIT_TIME;//APP首次启动时间
    public static boolean SYNC_TIME = false;//同步时间OK？
    public static boolean ISPERMISSION = false;
    public static int VERSION_CODE;
    /***护手助手***/
    static public String ACCOUNT;//账号
    static public String PASSWORD;//密码
    static public String TOKEN;
    public static final long START_TIME = System.currentTimeMillis();

    public static class PlatConfig {//系统读取配置参数项
        public final static String INIT_TAG = "INIT_TAG";//启动tag标志
        public final static int HTTP_TIMEOUT = 10 * 1000;//http超时 40s
        public final static int SCREEN_LOCK = 30 * 60 * 1000;//锁屏时间30分钟
        public final static short POLLING = 2 * 1000;//2秒心跳
        public final static short AFTERTOUCHTIME = 10 * 1000;//是否已经超过10秒没触摸
        public final static String LOGFILE_PATH = Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator).concat("_LOGV")
                .concat(File.separator);
        public final static boolean DOOR = false;
    }

    static public void init(Application app) {
        try {
            PackageInfo packageInfo = app.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(app.getPackageName(), 0);
            VERSION_CODE = packageInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        if (Plat.handler == null)
            handler = new Handler(Looper.getMainLooper());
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

    static public void pullConfigXml() throws IOException {
        try {
            PackageInfo packageInfo = app.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(app.getPackageName(), 0);
            VERSION_CODE = packageInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        String path = Environment.getExternalStorageDirectory()
                .getPath().concat(File.separator);
        File file = new File(path + "cheers_config.xml");
        if (!file.exists()) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(file);
                file.createNewFile();
                XmlSerializer xs = Xml.newSerializer();
                xs.setOutput(fos, "UTF_8");
                xs.startDocument("UTF-8", true);
                xs.startTag(null, "config");
                xs.attribute(null, "ver", String.valueOf(VERSION_CODE));
                xs.startTag(null, "default_host");
                xs.text(BuildConfig.default_host);
                xs.endTag(null, "default_host");
                xs.startTag(null, "default_port");
                xs.text(BuildConfig.default_port);
                xs.endTag(null, "default_port");
                xs.startTag(null, "res_path");
                xs.text(String.valueOf(Plat.RES_DEFAULT_PATH));
                xs.endTag(null, "res_path");
                xs.startTag(null, "res_port");
                xs.text(String.valueOf(Plat.RES_DEFAULT_PORT));
                xs.endTag(null, "res_port");
                xs.startTag(null, "officeid");
                xs.text("");
                xs.endTag(null, "officeid");
                xs.startTag(null, "officename");
                xs.text("");
                xs.endTag(null, "officename");
                xs.startTag(null, "wardid");
                xs.text("");
                xs.endTag(null, "wardid");
                xs.startTag(null, "wardname");
                xs.text("");
                xs.endTag(null, "wardname");
                xs.startTag(null, "bedno");
                xs.text("");
                xs.endTag(null, "bedno");
                xs.startTag(null, "hisbedno");
                xs.text("");
                xs.endTag(null, "hisbedno");
                xs.endTag(null, "config");
                xs.endDocument();
            } catch (IOException e) {

            } finally {
                if (fos != null)
                    fos.close();
            }
        }
        readConfigXML(file);
    }

    private static void readConfigXML(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        XmlPullParser xpp = Xml.newPullParser();
        try {
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("config".equals(tag)) {
                        int ver = Integer.parseInt(xpp.getAttributeValue(null, "ver"));
                        if (ver != VERSION_CODE) {
                            if (fis != null)
                                fis.close();
                            file.delete();
                            pullConfigXml();
                            return;
                        }
                    }
                    if ("default_host".equals(tag)) {
                        Plat.DEFAULT_HOST = xpp.nextText();
                    }
                    if ("default_port".equals(tag)) {
                        Plat.DEFAULT_PORT = Integer.parseInt(xpp.nextText());
                    }
                    if ("res_path".equals(tag)) {
                        String res_url = xpp.nextText();
                        if (StringUtils.isNotBlank(res_url)) {
                            if (res_url.startsWith("/")) {
                                res_url = res_url.substring(1, res_url.length());
                            }
                            if (res_url.endsWith("/")) {
                                res_url = res_url.substring(0, res_url.length() - 1);
                            }
                        }
                        Plat.RES_DEFAULT_PATH = res_url;
                    }
                    if ("res_port".equals(tag)) {
                        Plat.RES_DEFAULT_PORT = Integer.parseInt(xpp.nextText());
                    }
                    if ("officeid".equals(tag)) {
                        Plat.OFFICEID = xpp.nextText();
                    }
                    if ("officename".equals(tag)) {
                        Plat.OFFICENAME = xpp.nextText();
                    }
                    if ("wardid".equals(tag)) {
                        Plat.WARDID = xpp.nextText();
                    }
                    if ("wardname".equals(tag)) {
                        Plat.WARDNAME = xpp.nextText();
                    }
                    if ("bedno".equals(tag)) {
                        Plat.BEDNO = xpp.nextText();
                    }
                    if ("hisbedno".equals(tag)) {
                        Plat.HISBEDNO = xpp.nextText();
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } finally {
            if (fis != null)
                fis.close();
            ServerOpt.set(Plat.DEFAULT_HOST, Plat.DEFAULT_PORT);
        }
    }

}
