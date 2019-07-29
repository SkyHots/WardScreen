package com.cheerslife.tv.ui.form;

import android.os.Environment;
import android.util.Log;
import android.util.Xml;

import com.cheerslife.interfaces.Callback;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.callbacks.RCRetrofitCallback;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.plat.pojos.own.P_Wave;
import com.cheerslife.plat.pojos.own.door.P_DoorBed;
import com.cheerslife.tv.FeedDog.myseriabledoortest.comn.Device;
import com.cheerslife.tv.FeedDog.myseriabledoortest.comn.SerialPortManager;
import com.cheerslife.utils.StringUtils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import io.realm.ImportFlag;
import io.realm.Realm;
import io.realm.RealmResults;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Author:rent
 * date:2018/12/20
 * des:
 */
public class Manage extends com.cheerslife.lib_common.Manage {
    public static final String TAG = "Manage";
    static RealmResults<P_Wave> realmResults;

    public static boolean isAutoLogin() {
        try {
            FileInputStream fis = new FileInputStream(mFile);
            XmlPullParser xpp = Xml.newPullParser();
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("wardid".equals(tag) && StringUtils.isNotBlank(xpp.nextText())) {
                        return true;
                    }
                }
                eventType = xpp.next();
            }
        } catch (FileNotFoundException e) {
            return false;
        } catch (XmlPullParserException e) {
            return false;
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    private static File mFile = new File(Environment.getExternalStorageDirectory()
            .getPath().concat(File.separator) + "cheers_config.xml");

    static public void refreshConfig(String host, String port, String officeid,
                                     String officename, String wardid, String wardname,
                                     String bed, String hisBedNo, String InHosID, String InHosTimes) throws IOException {
        int ver = 0;
        String path = null;
        int res_port = 0;
        FileInputStream fis = new FileInputStream(mFile);
        XmlPullParser xpp = Xml.newPullParser();
        try {
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("config".equals(tag)) {
                        ver = Integer.parseInt(xpp.getAttributeValue(null, "ver"));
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
                        path = res_url;
                    }
                    if ("res_port".equals(tag)) {
                        res_port = Integer.parseInt(xpp.nextText());
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } finally {
            if (fis != null)
                fis.close();
//            ServerOpt.set(Plat.DEFAULT_HOST, Plat.DEFAULT_PORT);
        }
        mFile.delete();
        if (!mFile.exists()) {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(mFile);
                mFile.createNewFile();
                XmlSerializer xs = Xml.newSerializer();
                xs.setOutput(fos, "UTF_8");
                xs.startDocument("UTF-8", true);
                xs.startTag(null, "config");
                xs.attribute(null, "ver", String.valueOf(ver));
                xs.startTag(null, "default_host");
                xs.text(host);
                xs.endTag(null, "default_host");
                xs.startTag(null, "default_port");
                xs.text(port);
                xs.endTag(null, "default_port");
                xs.startTag(null, "res_path");
                xs.text(path);
                xs.endTag(null, "res_path");
                xs.startTag(null, "res_port");
                xs.text(res_port + "");
                xs.endTag(null, "res_port");
                xs.startTag(null, "officeid");
                xs.text(officeid);
                xs.endTag(null, "officeid");
                xs.startTag(null, "officename");
                xs.text(officename);
                xs.endTag(null, "officename");
                xs.startTag(null, "wardid");
                xs.text(wardid);
                xs.endTag(null, "wardid");
                xs.startTag(null, "wardname");
                xs.text(wardname);
                xs.endTag(null, "wardname");
                xs.startTag(null, "bedno");
                xs.text(bed);
                xs.endTag(null, "bedno");
                xs.startTag(null, "hisbedno");
                xs.text(hisBedNo);
                xs.endTag(null, "hisbedno");
                xs.startTag(null, "InHosID");
                xs.text(InHosID);
                xs.endTag(null, "InHosID");
                xs.startTag(null, "InHosTimes");
                xs.text(InHosTimes);
                xs.endTag(null, "InHosTimes");
                xs.endTag(null, "config");
                xs.endDocument();
            } catch (IOException e) {
            } finally {
                if (fos != null)
                    fos.close();
            }
        }
        readConfigXML(mFile);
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

    public static void requestAndSave(String officeID, String hisBedNo, Callback callback) {
        Response<RCRespone.DoorWayBedNoInfoRes> bedNoInfoRes = null;
        Call<RCRespone.DoorWayBedNoInfoRes> call = HttpRestCloudService.getInstance().GetBedInfo(officeID, hisBedNo);
        call.enqueue(new RCRetrofitCallback<RCRespone.DoorWayBedNoInfoRes>(null) {

            @Override
            protected boolean afterSuccess(RCRespone.DoorWayBedNoInfoRes result) {
                if (result != null) {
                    P_DoorBed doorBed = result.DATA;
                    if (doorBed != null) {
                        doorBed.init(null);
                        Plat.getRealm().executeTransaction(new Realm.Transaction() {
                            @Override
                            public void execute(Realm realm) {
                                realm.copyToRealmOrUpdate(doorBed, ImportFlag.CHECK_SAME_VALUES_BEFORE_SET);
                            }
                        });
                        callback.onSuccess(null);
                        return super.afterSuccess(result);
                    }
                }
                callback.onFailure(null);
                return super.afterSuccess(result);
            }
        });
    }

    private static String TAG_FEED = "feeddog";

    public static void setFeedDog() {
        Log.i(TAG_FEED, "准备喂狗");
        Device Device = new Device("/dev/ttyS4", "9600");
        if (SerialPortManager.instance().open(Device) != null) {
            Log.i(TAG_FEED, "打开 喂狗 成功");
            SerialPortManager.instance().sendCommand("7E10040000000000");
            Log.i(TAG_FEED, "喂狗 完成");
        } else {
            Log.i(TAG_FEED, "开启 喂狗 失败");
        }
    }


}
