package com.cheerslife.services;

import com.cheerslife.events.ConnectionModeChangedEvent;
import com.cheerslife.pojos.AbsObject;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;

abstract public class AbsService extends AbsObject {

    public AbsService() {
        EventUtils.regist(this);
    }

    @Override
    public void dispose() {
        super.dispose();
        EventUtils.unregist(this);
    }

    @Subscribe
    public void onEvent(ConnectionModeChangedEvent event) {
        int mode = event.connectionMode;
        switch (mode) {

            case ConnectivtyService.ConnectionMode_Broken:
                onDisconnected();
                break;
            case ConnectivtyService.ConnectionMode_Wifi:
                onConnected(true);
                break;
            case ConnectivtyService.ConnectionMode_Mobil:
                onConnected(false);
                break;

            default:
                break;
        }
    }

    protected void onDisconnected() {
    }

    protected void onConnected(boolean isWifi) {
    }

}
