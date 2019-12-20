package com.cheerslife.tv.ui.form;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.cheerslife.plat.Plat;

public class BootReceiver extends BroadcastReceiver {

    public BootReceiver() {

    }

    // : 2019/12/20 修改是启动门口屏幕还是床头屏幕
    @Override
    public void onReceive(Context context, Intent intent) {
        Log.e("qq", "onReceive: ACTION_BOOT_COMPLETED");
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Intent intent1 = new Intent(context, Plat.PlatConfig.DOOR ? WelcomeDoorActivity.class : WelcomeDoorActivity.class);
            intent1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent1);
        }
    }
}