package com.cheerslife.lib_common.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.ViewGroup;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ManagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = "ManagerAdapter";
    private List<MultiEntity> data = new ArrayList<>();
    private List<DelegateWrapper> delegateAdapters = new ArrayList<>();

    public <T, VH extends RecyclerView.ViewHolder> void addDelegate(IDelegateAdapter<T, VH> adapter) {
        Type genericSuperclass = adapter.getClass().getGenericInterfaces()[0];
        if (genericSuperclass instanceof ParameterizedType) {
            Class<?> type = (Class<?>) ((ParameterizedType) genericSuperclass).getActualTypeArguments()[0];
            delegateAdapters.add(new DelegateWrapper(adapter, type));
        }
    }

    public List<MultiEntity> getData() {
        return data;
    }

    public void append(MultiEntity data) {
        this.data.add(data);
        notifyItemInserted(getItemCount() - 1);
    }

    public void append(List data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        this.data.addAll(data);
        int startIndex = getData().indexOf(data.get(0));
        int endIndex = startIndex + data.size();
        notifyItemRangeInserted(startIndex, endIndex);
    }

    public void remove(MultiEntity data) {
        if (!this.data.contains(data)) {
            Log.w(TAG, "remove: the bean not in list");
            return;
        }
        int index = this.data.indexOf(data);
        this.data.remove(data);
        notifyItemRemoved(index);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        return delegateAdapters.get(viewType).adapter.onCreateViewHolder(viewGroup, viewType);
    }

    @Override
    public int getItemViewType(int position) {
        MultiEntity entity = getData().get(position);
        for (DelegateWrapper delegateAdapter : delegateAdapters) {
            Log.d(TAG, "getItemViewType1: " + (entity.getClass().equals(delegateAdapter.type)));
            Log.d(TAG, "getItemViewType2: " + entity.getClass());
            Log.d(TAG, "getItemViewType3: " + delegateAdapter.type);
            if (entity.getClass().equals(delegateAdapter.type) && delegateAdapter.adapter.isAvailable(entity)) {
                return delegateAdapters.indexOf(delegateAdapter);
            }
        }
        throw new RuntimeException("There has no adapter available");
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        int viewType = holder.getItemViewType();
        IDelegateAdapter adapter = delegateAdapters.get(viewType).adapter;
        adapter.onBindViewHolder(holder, getData().get(position), position);
    }

    private class DelegateWrapper {
        IDelegateAdapter adapter;
        Class<?> type;

        public DelegateWrapper(IDelegateAdapter adapter, Class<?> type) {
            this.adapter = adapter;
            this.type = type;
        }
    }
}
