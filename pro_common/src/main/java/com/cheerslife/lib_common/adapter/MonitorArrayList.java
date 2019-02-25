package com.cheerslife.lib_common.adapter;

import java.util.ArrayList;
import java.util.Collection;

public class MonitorArrayList<T> extends ArrayList<T> {
    private OnArraySizeChangeListener listener;

    public void setOnArraySizeChangedListener(OnArraySizeChangeListener listener) {
        this.listener = listener;
    }

    @Override
    public boolean add(T t) {
        boolean add = super.add(t);
        if (listener != null) {
            listener.onSizeChanged(size());
        }
        return add;
    }

    @Override
    public void add(int index, T t) {
        super.add(index, t);
        if (listener != null) {
            listener.onSizeChanged(size());
        }
    }

    @Override
    public T set(int index, T element) {
        T t = super.set(index, element);
        if (listener != null) {
            listener.onSizeChanged(size());
        }
        return t;
    }

    @Override
    public boolean remove(Object o) {
        boolean remove = super.remove(o);
        if (listener != null) {
            if (isEmpty()) {
                listener.onListEmpty();
            } else {
                listener.onSizeChanged(size());
            }
        }
        return remove;
    }

    @Override
    public T remove(int index) {
        T entity = super.remove(index);
        if (listener == null) {
            return entity;
        } else {
            if (isEmpty()) {
                listener.onListEmpty();
            } else {
                listener.onSizeChanged(size());
            }
            return entity;
        }
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        super.removeRange(fromIndex, toIndex);
        if (listener != null) {
            if (isEmpty()) {
                listener.onListEmpty();
            } else {
                listener.onSizeChanged(size());
            }
        }
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean removeAll = super.removeAll(c);
        if (listener != null) {
            if (isEmpty()) {
                listener.onListEmpty();
            } else {
                listener.onSizeChanged(size());
            }
        }
        return removeAll;
    }

    public interface OnArraySizeChangeListener {
        void onSizeChanged(int size);

        void onListEmpty();
    }
}
