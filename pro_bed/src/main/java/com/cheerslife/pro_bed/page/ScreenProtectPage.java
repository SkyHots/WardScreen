package com.cheerslife.pro_bed.page;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import com.cheerslife.lib_common.application.BaseFragment;
import com.cheerslife.lib_common.utils.ScreenHelper;
import com.cheerslife.plat.MMKVUtils;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.SystemConfig;
import com.cheerslife.pro_bed.R;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.ButtonUtils;
import com.cheerslife.utils.FileUtils;
import com.cheerslife.utils.api.TimeUtils;

import java.util.List;

public class ScreenProtectPage extends BaseFragment {

    private static final String TAG = "ScreenProtectPage";
    public static final String IS_TEST = "IS_TEST";
    private static Handler mHandler;
    //间歇性亮屏时间段
    private static final int ON_TIME = 30000;
    private static int flag;

    private static boolean isScreenOn;
    private AlarmManager mManager;
    private PendingIntent mPendingIntent;

    public ScreenProtectPage() {
    }

    @Override
    protected void initWidget() {
        mHandler = new Handler();
        flag = 0;
        ScreenHelper.saveScreenBrightness(mActivity, 0);

        View view = mRootView.findViewById(R.id.tv);
        view.setOnClickListener(v -> {
            boolean clickTimes = ButtonUtils.isButtonClickTimes(view, (short) 1, 1000);
            //双击亮屏
            if (clickTimes) {
                UIService.getInstance().returnHome();
                ScreenHelper.saveScreenBrightness(mActivity, 255);
            }
        });

        screenOff();
        mManager = (AlarmManager) mActivity.getSystemService(Service.ALARM_SERVICE);
        Intent intent = new Intent(mActivity, PullFaceReceiver.class);
        intent.setAction("repeating");
        mPendingIntent = PendingIntent.getBroadcast(mActivity, 0, intent, 0);
        long triggerAtTime = SystemClock.elapsedRealtime();
        long interval = 60000;
        mManager.setRepeating(AlarmManager.ELAPSED_REALTIME, triggerAtTime, interval, mPendingIntent);
    }

    public static class PullFaceReceiver extends BroadcastReceiver {

        public PullFaceReceiver() {
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            if ("repeating".equals(intent.getAction())) {
                int time = getTime();
                flag++;
                saveLog("flag=" + flag + ",getTime=" + time + ",isScreenOn=" + isScreenOn + ",getCurrentPage=" + UIService.getInstance().getTop().getCurrentPageKey());
                if (flag >= time) {
                    flag = 0;
                    mHandler.removeCallbacksAndMessages(null);
                    screenOn();
                    mHandler.postDelayed(ScreenProtectPage::screenOff, ON_TIME);
                }
            }
        }
    }

    private static void saveLog(String content) {
        String path = Plat.PlatConfig.LOGFILE_PATH_SCREEN_OFF + TimeUtils.dateFormat(Plat.INIT_TIME, TimeUtils.SDF_DATE_3) + ".txt";
        String date = TimeUtils.getNowTimeToString(TimeUtils.SDF_DEFAULT);
        String TAG = "\r\n" + date + "----->" + content + "\r\n";
        FileUtils.writeFile(path, TAG, true);
    }

    private static int getTime() {
        int time = 30;
        List<SystemConfig> list = MMKVUtils.readSystemConfigList();
        for (SystemConfig config : list) {
            if ("床头屏息屏时间间隔(分钟)".equals(config.ConfigName)) {
                try {
                    time = Integer.parseInt(config.ConfigValue);
                } catch (Exception ignored) {
                }
                break;
            }
        }
        return time;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.e(TAG, "onResume: ");
    }

    private static void screenOff() {
        isScreenOn = false;
        saveLog("息屏" + "，息屏间隔: " + getTime() + "分钟");
        Settings.System.putInt(Plat.app.getContentResolver(),
                Settings.System.SCREEN_OFF_TIMEOUT, 20 * 1000);
    }

    private static void screenOn() {
        isScreenOn = true;
        saveLog("亮屏");
        PowerManager pm = (PowerManager) Plat.app.getSystemService(Context.POWER_SERVICE);
        @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                        TAG);
        mWakeLock.acquire(1000);
        mWakeLock.release();
        Settings.System.putInt(Plat.app.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
    }

    @Override
    public void onDestroy() {
        PowerManager pm = (PowerManager) mActivity.getSystemService(Context.POWER_SERVICE);
        @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock mWakeLock =
                pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                        TAG);
        mWakeLock.acquire(1000);
        mWakeLock.release();
        Settings.System.putInt(mActivity.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, Integer.MAX_VALUE);
        ScreenHelper.saveScreenBrightness(mActivity, 255);
        Log.e(TAG, "onDestroy: ");
        mHandler.removeCallbacksAndMessages(null);
        if (mManager != null)
            mManager.cancel(mPendingIntent);
        super.onDestroy();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.bed_screen_protect_page;
    }

}