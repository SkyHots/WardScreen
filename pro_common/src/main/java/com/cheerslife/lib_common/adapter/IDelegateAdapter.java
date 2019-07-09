package com.cheerslife.lib_common.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.ViewGroup;

import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;

import java.util.List;

public interface IDelegateAdapter<T, VH extends RecyclerView.ViewHolder> {
    boolean isAvailable(T entity);

    VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType);

    void onBindViewHolder(VH holder, T entity, int position);

    void setOnItemClickListener(OnItemClickListener<T, VH> listener);

    void setData(List<T> data,RecyclerView.Adapter<RecyclerView.ViewHolder> adapter);

    interface OnItemClickListener<T, VH extends RecyclerView.ViewHolder> {
        void onItemClick(VH holder, T p_systemMessagePojo);
    }
}
