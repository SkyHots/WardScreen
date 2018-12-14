package com.cheerslife.lib_common.adapter;

import android.support.v7.widget.RecyclerView;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseAdapter<T, VH extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<VH> {
    private static final String TAG = "BaseAdapter";
    private List<T> data = new ArrayList<>();

    public List<T> getData() {
        return data;
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public void append(T data) {
        this.data.add(data);
        notifyItemInserted(getItemCount() - 1);
    }

    public void append(List<T> data) {
        int start = getItemCount() - 1;
        this.data.addAll(data);
        int end = getItemCount() - 1;
        notifyItemRangeInserted(start, end);
    }

    public void remove(T data) {
        if (!this.data.contains(data)) {
            Log.w(TAG, "remove: the bean not in list");
            return;
        }
        int index = this.data.indexOf(data);
        this.data.remove(data);
        notifyItemRemoved(index);
    }


}
