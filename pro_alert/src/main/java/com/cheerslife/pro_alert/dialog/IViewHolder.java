package com.cheerslife.pro_alert.dialog;

import android.app.Dialog;
import android.content.Context;

public interface IViewHolder<T> {
    boolean isAvailable(T entity);

    void initView(Context context);

    void bindView(T entity);

    void showView(Dialog dialog);
}
