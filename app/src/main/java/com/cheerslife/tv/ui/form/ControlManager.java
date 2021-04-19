package com.cheerslife.tv.ui.form;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.util.Log;
import android.util.Xml;

import com.cheerslife.BuildConfig;
import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.dictionary.ServerOpt;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.api.AppUtils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2021/01/12
 *     desc   :
 * </pre>
 */
public class ControlManager {

    private static final String TAG = "ControlManager";

    public static String DEFAULT_HOST;
    private static int DEFAULT_PORT;
    private static String OFFICEID;
    private static String OFFICENAME;
    private static String WARDID;
    private static String WARDNAME;
    private static String BEDNO;
    private static String HISBEDNO;

    public static String getMac() {
        String strMacAddr = "";
        try {
            ConnectivityManager manager = (ConnectivityManager) Plat.app.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo info = manager.getActiveNetworkInfo();
            if (info != null) {
                // 判断网络是wifi还是
                NetworkInfo wifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                if (wifi != null && wifi.isConnected()) {
                    strMacAddr = getWlanMac();
                } else {
                    strMacAddr = getWireMac();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            strMacAddr = getWireMac();
        }
        if (BuildConfig.DEBUG)
            Log.e(TAG, "getMac= " + strMacAddr);
        return strMacAddr;
    }

    /**
     * 获取设备本地IP
     */
    protected static String getLocalIP() {
        String ip = null;
        try {
            ConnectivityManager manager = (ConnectivityManager) Plat.app.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo info = manager.getActiveNetworkInfo();
            if (info != null) {
                // 判断网络是wifi还是
                NetworkInfo wifi = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                if (wifi != null && wifi.isConnected()) {
                    ip = getWifiIp();
                } else {
                    ip = getLocaleIp();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            ip = getLocaleIp();
        }
        if (BuildConfig.DEBUG)
            Log.e(TAG, "getLocalIP=" + ip);
        return ip;
    }

    private static String getWlanMac() {
        String macAddress = null;
        String str = "";
        try {
            //linux下查询网卡mac地址的命令
            Process pp = Runtime.getRuntime().exec("cat /sys/class/net/wlan0/address");
            InputStreamReader ir = new InputStreamReader(pp.getInputStream());
            LineNumberReader input = new LineNumberReader(ir);

            for (; null != str; ) {
                str = input.readLine();
                if (str != null) {
                    macAddress = str.trim();// 去空格
                    break;
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            macAddress = null;
        }
        return macAddress;
    }

    //得到有线网卡的MAC地址
    public static String getWireMac() {
        String strMacAddress = null;
        try {
            byte[] b = NetworkInterface.getByName("eth0")
                    .getHardwareAddress();
            StringBuffer buffer = new StringBuffer();
            for (int i = 0; i < b.length; i++) {
                if (i != 0) {
                    buffer.append(':');
                }
                System.out.println("b:" + (b[i] & 0xFF));
                String str = Integer.toHexString(b[i] & 0xFF);
                buffer.append(str.length() == 1 ? 0 + str : str);
            }
            strMacAddress = buffer.toString().toUpperCase();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strMacAddress;
    }

    private static String getDeviceID() {
        @SuppressLint("HardwareIds") String id = Settings.Secure.getString(Plat.app.getContentResolver(),
                Settings.Secure.ANDROID_ID);
        return id == null ? "" : id;
    }

    public static String getLocaleIp() {
        try {
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements(); ) {
                NetworkInterface intf = en.nextElement();
                if (!intf.getDisplayName().equals("eth0"))
                    continue;
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements(); ) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress instanceof Inet4Address) {
                        return inetAddress.getHostAddress().toString();
                    }
                }
            }
        } catch (SocketException ex) {
        }
        return null;
    }

    public static String getWifiIp() {
        //获取wifi服务
        WifiManager wifiManager = (WifiManager) Plat.app.getSystemService(Context.WIFI_SERVICE);
        //判断wifi是否开启
        if (!wifiManager.isWifiEnabled()) {
            wifiManager.setWifiEnabled(true);
        }
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        int ipAddress = wifiInfo.getIpAddress();
        return intToIp(ipAddress);
    }

    private static String intToIp(int i) {
        return (i & 0xFF) + "." +
                ((i >> 8) & 0xFF) + "." +
                ((i >> 16) & 0xFF) + "." +
                (i >> 24 & 0xFF);
    }

    public static void getLocaleConfig(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        XmlPullParser xpp = Xml.newPullParser();
        try {
            xpp.setInput(fis, "UTF-8");
            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    String tag = xpp.getName();
                    if ("default_host".equals(tag)) {
                        DEFAULT_HOST = xpp.nextText();
                    }
                    if ("default_port".equals(tag)) {
                        DEFAULT_PORT = Integer.parseInt(xpp.nextText());
                    }
                    if ("officeid".equals(tag)) {
                        OFFICEID = xpp.nextText();
                    }
                    if ("officename".equals(tag)) {
                        OFFICENAME = xpp.nextText();
                    }
                    if ("wardid".equals(tag)) {
                        WARDID = xpp.nextText();
                    }
                    if ("wardname".equals(tag)) {
                        WARDNAME = xpp.nextText();
                    }
                    if ("bedno".equals(tag)) {
                        BEDNO = xpp.nextText();
                    }
                    if ("hisbedno".equals(tag)) {
                        HISBEDNO = xpp.nextText();
                    }
                }
                eventType = xpp.next();
            }
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } finally {
            fis.close();
        }
    }

    public static void refreshLocaleConfig(File mFile, String host, String port, String officeID,
                                           String officeName, String wardID, String wardName,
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
            fis.close();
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
                xs.startTag(null, "officeID");
                xs.text(officeID);
                xs.endTag(null, "officeID");
                xs.startTag(null, "officeName");
                xs.text(officeName);
                xs.endTag(null, "officeName");
                xs.startTag(null, "wardID");
                xs.text(wardID);
                xs.endTag(null, "wardID");
                xs.startTag(null, "wardName");
                xs.text(wardName);
                xs.endTag(null, "wardName");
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
            } catch (IOException ignored) {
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
            fis.close();
            ServerOpt.set(Plat.DEFAULT_HOST, Plat.DEFAULT_PORT);
        }
    }

    //根据mac地址从服务器拉取配置信息
    public static void getConfigServe(CallBackConfigInterface callBack) {
        String mac = getMac();
        // TODO: 2021/1/12 请求接口获取网络配置信息
        HttpRestCloudService.getInstance().GetClientInfoByMAC(mac)
                .enqueue(new Callback<RCRespone.ScreenConfigResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<RCRespone.ScreenConfigResponse> call,
                                           @NonNull Response<RCRespone.ScreenConfigResponse> response) {
                        if (response.body() != null && response.isSuccessful()) {
                            RCRequest.ScreenConfig data = response.body().DATA;
                            if (data != null)
                                callBack.onSuccess(data);
                            else
                                callBack.onFail(new Throwable("data is null!"));
                        } else {
                            callBack.onFail(new Throwable("onResponseFail!" + response.message()));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<RCRespone.ScreenConfigResponse> call, @NonNull Throwable t) {
                        callBack.onFail(t);
                    }
                });
    }

    /**
     * @param type 程序类型  wardscreenbed wardscreendoor corridor
     */
    public static void changeConfig(String type, ChangeClientConfigInterface callBack) {
        RCRequest.ScreenConfig config = new RCRequest.ScreenConfig();
        config.setDEVICE_ID(getDeviceID());
        config.setMAC(getMac());
        config.setBED_NO(Plat.BEDNO);
        config.setCLIENT_IP(getLocalIP());
        config.setLAST_RESTART_TIME(MMKVUtils.readLastRebootTime());
        config.setOFFICE_ID(Plat.OFFICEID);
        config.setOFFICE_NAME(Plat.OFFICENAME);
        config.setSERVER_IP(Plat.DEFAULT_HOST);
        config.setSERVER_PORT(Plat.DEFAULT_PORT + "");
        config.setVERSION(AppUtils.getVersionName(Plat.app));
        config.setWARD_ID(Plat.WARDID);
        config.setWARD_NAME(Plat.WARDNAME);
        config.setSTATE(1);
        config.setPROGRAM_TYPE(type);
        config.setMODIFY_SOURCE(0);
        config.setLAST_CHECK_TIME(null);

        // TODO: 2021/4/19 同步客户端信息到数据库
        HttpRestCloudService.getInstance().SyncClientInfo(config)
                .enqueue(new Callback<RCRespone.ClientInfoResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<RCRespone.ClientInfoResponse> call,
                                           @NonNull Response<RCRespone.ClientInfoResponse> response) {
                        if (response.body() != null && response.isSuccessful()) {
                            callBack.onSuccess("success");
                        } else {
                            callBack.onFail(new Throwable("onResponseFail"));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<RCRespone.ClientInfoResponse> call, @NonNull Throwable t) {
                        callBack.onFail(new Throwable("onResponseFail"));
                    }
                });
    }

    private static AlarmManager mManager;
    private static PendingIntent mPendingIntent;

    // TODO: 2021/4/22 检查程序的运行状态
    public static void runPolling() {
        mManager = (AlarmManager) Plat.app.getSystemService(Service.ALARM_SERVICE);
        Intent intent = new Intent(Plat.app, PollingReceiver.class);
        intent.setAction("polling");
        mPendingIntent = PendingIntent.getBroadcast(Plat.app, 0, intent, 0);
        long triggerAtTime = SystemClock.elapsedRealtime();
        long interval = 3 * 60000;
        mManager.setRepeating(AlarmManager.ELAPSED_REALTIME, triggerAtTime, interval, mPendingIntent);
    }

    public static class PollingReceiver extends BroadcastReceiver {

        public PollingReceiver() {
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            if ("polling".equals(intent.getAction())) {
                if (BuildConfig.DEBUG)
                    Log.e(TAG, "Polling Running !!! ");
                String routingKey = "Cheerslife.ClientHealthCheck";
                RabbitMQManager.getInstance().publish(getDeviceID(), routingKey);
            }
        }
    }

    public static void cancelPolling() {
        if (mManager != null && mPendingIntent != null)
            mManager.cancel(mPendingIntent);
    }

    /**
     * 启动自动更新服务
     */
    public static void startUpdateService() {
        PackageManager packageManager = Plat.app.getPackageManager();
        List<PackageInfo> packageInfos = packageManager.getInstalledPackages(0);
        List<String> packageNames = new ArrayList<>();
        for (int i = 0; i < packageInfos.size(); i++) {
            String packName = packageInfos.get(i).packageName;
            packageNames.add(packName);
        }
        boolean isInstall = packageNames.contains("com.cheerslife.updateservice");

        if (isInstall) {
            if (!updateServerIsRun(Plat.app)) {
                Intent service = new Intent();
                service.setAction("com.cheerslife.updateservice.updateservice.ApkService");
                service.setPackage("com.cheerslife.updateservice");
                Plat.app.startService(service);
                Log.e(TAG, "启动自动更新服务成功。");
            } else {
                Log.e(TAG, "自动更新服务已经启动。");
            }
        } else {
            // TODO: 2021/1/12 启动自动更新服务失败，原因是设备没有安装自动更新服务
            Log.e(TAG, "启动自动更新服务失败，原因是设备没有安装自动更新服务。");
        }
    }

    private static boolean updateServerIsRun(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningServiceInfo> list = am.getRunningServices(100);
        boolean isAppRunning = false;
        String MY_PKG_NAME = "com.cheerslife.updateservice";
        for (ActivityManager.RunningServiceInfo info : list) {
            if (info.service.getPackageName().equals(MY_PKG_NAME)) {
                isAppRunning = true;
                break;
            }
        }
        return isAppRunning;
    }

    //拉取配置信息回调
    public interface CallBackConfigInterface {
        //拉取配置信息成功  检测ip是否有变化  无变化（则更新本地缓存并登录）有变化（检测ip是否可用   ip可用则刷新本地缓存数据   ip不可用使用接口告知服务器，并使用以前的ip，修改本地缓存数据之后再登录。）
        void onSuccess(RCRequest.ScreenConfig serverConfig);

        //拉取配置信息失败  直接使用登录输入的配置信息或者使用本地缓存的配置信息登录
        void onFail(Throwable throwable);
    }

    //修改配置信息回调
    public interface ChangeClientConfigInterface {
        //修改配置信息成功
        void onSuccess(String msg);

        //修改配置信息失败
        void onFail(Throwable throwable);
    }

    /**
     * @param dType   1.床头屏 2.门口屏 3.走廊屏
     * @param logType 1.登录失败 2.启动升级服务失败
     * @param msg     失败原因
     */
    public static void postAppVersion(int dType, String logType, String msg) {
        String deviceID = getMac();
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏";
        String officeID = Plat.OFFICEID;
        String wardID = Plat.WARDID;
        String bedNo = Plat.BEDNO;

        //当前断网设备的数据
        String logLevel = "INFO";

        String logMsg = "Version: " + AppUtils.getVersionName(Plat.app) + ", " + msg;
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        RCRequest.PostWifiBean mNetBean = null;
        if (dType == 1) {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, bedNo, deviceType, deviceID, logType, logLevel, logMsg,
                    time);
        } else if (dType == 2) {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, deviceType, deviceID, logType, logLevel, logMsg, time);
        } else if (dType == 3) {
            mNetBean = new RCRequest.PostWifiBean(officeID, deviceType, deviceID, logType, logLevel, logMsg, time);
        }
        Call<RCRespone.LogResponse> call = HttpRestCloudService.getInstance().AddDeviceLogRecord(mNetBean);
        call.enqueue(new retrofit2.Callback<RCRespone.LogResponse>() {
            @Override
            public void onResponse(@NonNull Call<RCRespone.LogResponse> call,
                                   @NonNull Response<RCRespone.LogResponse> response) {

            }

            @Override
            public void onFailure(@NonNull Call<RCRespone.LogResponse> call, @NonNull Throwable t) {

            }
        });
    }
}
