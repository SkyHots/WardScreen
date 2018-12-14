package com.cheerslife.lib_common.rabbit;

public interface IFormat<T> {
    T format(String message);
}
