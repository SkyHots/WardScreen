package com.cheerslife.tv.ui.form;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.support.annotation.NonNull;

import com.cheerslife.lib_common.io.clouds.HttpRestCloudService;
import com.cheerslife.lib_common.io.clouds.pojos.RCRequest;
import com.cheerslife.lib_common.io.clouds.pojos.RCRespone;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.api.AppUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Response;

/**
 * <pre>
 *     author : fupp-
 *     time   : 2020/06/01
 *     desc   :
 * </pre>
 */
public class WifiHelper {

    private static final String TAG = "WifiHelper";

    // : 2020/5/29 wifi重连身份验证出现问题
    static void resetWifi() {
        LogFile.saveWifiLog("Reset Wifi");
        WifiManager wifiManager = (WifiManager) Plat.app.getSystemService(Context.WIFI_SERVICE);
        if (wifiManager != null) {
            if (wifiManager.getWifiState() == WifiManager.WIFI_STATE_ENABLED) {
                ConnectivityManager connManager = (ConnectivityManager) Plat.app.getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkInfo wifiInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                NetworkInfo.DetailedState detailedState = wifiInfo.getDetailedState();
                // : 2020/6/2 指定wifi名称连接
                //                    connect(wifiManager, "9H-HIS", "23271699");
                WifiInfo info = wifiManager.getConnectionInfo();
                LogFile.saveWifiLog("Wifi State: " + detailedState + "\n WifiInfo: " + info.toString());
                wifiManager.setWifiEnabled(false);
                LogFile.saveWifiLog("Set Wifi Disabled");
                new Handler().postDelayed(() -> {
                    LogFile.saveWifiLog("Set Wifi Enabled");
                    wifiManager.setWifiEnabled(true);
                }, 5000);
            } else {
                new Handler().postDelayed(() -> {
                    LogFile.saveWifiLog("Set Wifi Enabled");
                    wifiManager.setWifiEnabled(true);
                }, 5000);
            }
        }
    }

    /**
     * 尝试连接指定wifi
     *
     * @param ssid     wifi名
     * @param password 密码
     * @return 是否连接成功
     */
    public static boolean connect(WifiManager mWifiManager, @NonNull String ssid, @NonNull String password) {
        int networkId = mWifiManager.addNetwork(newWifiConfig(ssid, password, true));
        mWifiManager.saveConfiguration();
        return mWifiManager.enableNetwork(networkId, true);
    }

    /**
     * 根据wifi名与密码配置 WiFiConfiguration, 每次尝试都会先断开已有连接
     *
     * @param isClient 当前设备是作为客户端,还是作为服务端, 影响SSID和PWD
     */
    @NonNull
    private static WifiConfiguration newWifiConfig(String ssid, String password, boolean isClient) {
        WifiConfiguration config = new WifiConfiguration();
        config.allowedAuthAlgorithms.clear();
        config.allowedGroupCiphers.clear();
        config.allowedKeyManagement.clear();
        config.allowedPairwiseCiphers.clear();
        config.allowedProtocols.clear();
        if (isClient) {//作为客户端, 连接服务端wifi热点时要加双引号
            config.SSID = "\"" + ssid + "\"";
            config.preSharedKey = "\"" + password + "\"";
        } else {//作为服务端, 开放wifi热点时不需要加双引号
            config.SSID = ssid;
            config.preSharedKey = password;
        }
        config.hiddenSSID = true;
        config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
        config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
        config.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
        config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
        config.status = WifiConfiguration.Status.ENABLED;
        return config;
    }

    public static void postAppVersion() {
        String macAddress = AppUtils.getMacAddress();
        String deviceID = macAddress == null ? "mac is null" : macAddress;
        String deviceType = Plat.PlatConfig.DOOR ? "门口屏" : "床头屏";
        String officeID = Plat.OFFICEID;
        String wardID = Plat.WARDID;
        String bedNo = Plat.BEDNO;

        //当前断网设备的数据
        String logType = "VERSION";
        String logLevel = "INFO";

        String logMsg = "Version: " + AppUtils.getVersionName(Plat.app);
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        RCRequest.PostWifiBean mNetBean;
        if (Plat.PlatConfig.DOOR) {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, deviceType, deviceID, logType, logLevel, logMsg, time);
        } else {
            mNetBean = new RCRequest.PostWifiBean(officeID, wardID, bedNo, deviceType, deviceID, logType, logLevel, logMsg,
                    time);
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
