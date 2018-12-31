package com.cheerslife.pro_alert.adapter;

import android.support.annotation.CallSuper;
import android.support.v7.widget.RecyclerView;

import com.cheerslife.lib_common.adapter.IDelegateAdapter;

import java.util.List;

public abstract class AbsDelegateAdapter<T, VH extends RecyclerView.ViewHolder> implements IDelegateAdapter<T, VH> {
    protected OnItemClickListener<T, VH> listener;
    protected List<T> data;

    @Override
    public void setData(List<T> data) {
        this.data = data;
    }

    protected int getItemCount() {
        return data == null ? 0 : data.size();
    }

    @Override
    @CallSuper
    public void onBindViewHolder(VH holder, T entity, int position) {
        holder.itemView.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            int itemCount = getItemCount();
            if (adapterPosition >= itemCount) {
                return;
            }
            if (listener != null) {
                listener.onItemClick(holder, data.get(holder.getAdapterPosition()));
            }
        });
    }

    @Override
    public void setOnItemClickListener(OnItemClickListener<T, VH> listener) {
        this.listener = listener;
    }
}
