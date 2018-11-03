package com.cheerslife.tv;

import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.api.ResourcesUtils;

import java.util.Objects;

public class TVApp extends PlatApp {
    protected static final String SERVICE_HOST = "127.0.0.1";
    protected static final int ecsPort = 80;
    protected static final String MQTT_HOST = "192.168.0.1";
    protected static final int acsHost = 1883;


    @Override
    protected void init() {
        super.init();

        initPlatParam();
        if (Objects.equal(this.getPackageName(),
                "com.robam.roki")) {
            AppExtendDic.init(this);
            StoreService.getInstance().init(this);
            AdvertManager.getInstance().init(this);
            NotifyService.getInstance().init(this);
            startUI();
        }
    }

    protected void initPlatParam() {

    }

    protected void startUI() {
        String uiConfig = ResourcesUtils.raw2String(R.raw.ui);
        UIService.getInstance().loadConfig(uiConfig);
    }
}
