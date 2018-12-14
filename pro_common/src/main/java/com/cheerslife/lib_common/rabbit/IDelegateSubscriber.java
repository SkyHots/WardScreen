package com.cheerslife.lib_common.rabbit;

public interface IDelegateSubscriber {
    boolean isAvailable(String list);

    void dispatch(String entities);
}
