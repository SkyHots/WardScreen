package com.cheerslife.lib_common.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.ViewGroup;

import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ManagerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final String TAG = "ManagerAdapter";
    private List data = new ArrayList<>();
    private List<DelegateWrapper> delegateAdapters = new ArrayList<>();

    public <T, VH extends RecyclerView.ViewHolder> void addDelegate(IDelegateAdapter<T, VH> adapter) {
        Type genericInterfaces = adapter.getClass().getGenericSuperclass();
//        if (genericInterfaces.length == 0) {
//            return;
//        }
//        Type genericSuperclass = genericInterfaces;
        if (genericInterfaces instanceof ParameterizedType) {
            Class<?> type = (Class<?>) ((ParameterizedType) genericInterfaces).getActualTypeArguments()[0];
            adapter.setData(data);
            delegateAdapters.add(new DelegateWrapper(adapter, type));
        }
    }

    public List getData() {
        return data;
    }

    public void append(Object data) {
        int index = getItemCount() - 1;
        append(index < 0 ? 0 : index, data);
    }

    public void append(int index, Object entity) {
        if (entity == null) {
            return;
        }
        data.add(index, entity);
        notifyItemInserted(data.indexOf(entity));
    }

    public void update(Object entity) {
        if (entity == null) {
            return;
        }
        int index = data.indexOf(entity);
        data.set(index, entity);
        notifyItemChanged(index);
    }

    public void appendAll(List data) {
        int index = getItemCount() - 1;
        appendAll(index < 0 ? 0 : index, data);
    }

    public void appendAll(int index, List data) {
        if (data == null || data.isEmpty()) {
            return;
        }
        this.data.addAll(index, data);
        int startIndex = getData().indexOf(data.get(0));
        int endIndex = startIndex + data.size();
        notifyItemRangeInserted(startIndex, endIndex);
    }

    public void makeItemTop(Object entity) {
        int index = getData().indexOf(entity);
        if (index == -1) {
            Log.w(TAG, "makeItemTop: do not container this entity " + entity);
            return;
        }
        makeItemTop(index);
    }

    public void makeItemTop(int source) {
        moveItemToPosition(source, 0);
    }

    public final void moveItemToPosition(int source, int target) {
        Object entity = getData().get(source);
        getData().remove(source);
        getData().add(target, entity);
        notifyItemMoved(source, target);
    }

    public void remove(Object data) {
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
        Object entity = getData().get(position);
        for (DelegateWrapper delegateAdapter : delegateAdapters) {
            Log.d(TAG, "getItemViewType1: " + (entity.getClass().equals(delegateAdapter.type)));
            Log.d(TAG, "getItemViewType2: " + entity.getClass());
            Log.d(TAG, "getItemViewType3: " + delegateAdapter.type);
            if ((entity.getClass().equals(delegateAdapter.type) || delegateAdapter.type.isAssignableFrom(entity.getClass()))
                    && delegateAdapter.adapter.isAvailable(entity)) {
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

    public void remove(int startIndex, int length) {
        for (int i = 0; i < length; i++) {
            data.remove(startIndex + i);
        }
        notifyItemRangeRemoved(startIndex, length);
    }

    public void removeAll(List entities) {
        for (Object entity : entities) {
            int index = data.indexOf(entity);
            if (index != -1) {
                data.remove(entity);
                notifyItemRemoved(index);
            }
        }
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
