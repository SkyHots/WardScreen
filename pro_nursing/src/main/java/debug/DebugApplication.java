package debug;

import android.util.Log;

import com.cheerslife.lib_common.application.BaseApplication;
import com.cheerslife.plat.Plat;
import com.cheerslife.tv.pro_nursing.R;
import com.cheerslife.tv.pro_nursing.cloud.NurseCloudService;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ResourcesUtils;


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
        NurseCloudService.initRestfulApi();
    }

    protected void startUI() {
        String uiConfig = ResourcesUtils.raw2String(R.raw.nurse_ui);
        UIService.getInstance().loadConfig(uiConfig);
    }
}
