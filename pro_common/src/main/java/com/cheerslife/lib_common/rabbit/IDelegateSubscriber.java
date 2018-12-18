package com.cheerslife.lib_common.rabbit;

public interface IDelegateSubscriber<T> {
    boolean isAvailable(String message);

    void dispatch(T entities);

    T format(String message);
}
