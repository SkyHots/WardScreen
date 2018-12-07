package edu_debug;

import android.util.Log;

import com.cheerslife.lib_common.application.BaseApplication;


public class DebugApplication extends BaseApplication {
    private static final String TAG = "DebugApplication";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: ");
        startUI();
//        SkinManager.getInstance().init(this);
    }

    @Override
    public void initModule() {
    }

    protected void startUI() {
//        String uiConfig = ResourcesUtils.raw2String(R.raw.nurse_ui);
//        UIService.getInstance().loadConfig(uiConfig);
    }
}
