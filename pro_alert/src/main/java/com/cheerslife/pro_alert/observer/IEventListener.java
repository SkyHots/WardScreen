package com.cheerslife.pro_alert.observer;

import java.util.List;

public interface IEventListener<T> {
    void onEventEnter(List<T> entities);

    void onEventChanged(List<T> entities);

    void onEventCancel(List<T> entities);
}
