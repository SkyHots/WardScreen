package com.cheerslife.lib_common.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.ViewGroup;

public interface IDelegateAdapter<T, VH extends RecyclerView.ViewHolder> {
    boolean isAvailable(T entity);

    VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType);

    void onBindViewHolder(VH holder, T entity, int position);
}
