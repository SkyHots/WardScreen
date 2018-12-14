package com.cheerslife.lib_common.adapter;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.support.annotation.ColorRes;
import android.support.annotation.IdRes;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import com.cheerslife.ui.view.FontIconView;

public abstract class BaseCovertAdapter<T> extends BaseAdapter<T, BaseCovertAdapter.CovertViewHolder> {
    private static final String TAG = "BaseCovertAdapter";
    private int layoutRes;

    public BaseCovertAdapter(int layoutRes) {
        this.layoutRes = layoutRes;
    }

    @NonNull
    public CovertViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new CovertViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(layoutRes, viewGroup, false));
    }

    public void onBindViewHolder(@NonNull CovertViewHolder viewHolder, int i) {
        covert(viewHolder, getData().get(i), viewHolder.getAdapterPosition());
    }

    protected abstract void covert(CovertViewHolder holder, T data, int position);

    class CovertViewHolder extends RecyclerView.ViewHolder {

        public CovertViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        private <T extends View> T getView(@IdRes int id) {
            return itemView.findViewById(id);
        }

        public void setText(@IdRes int id, CharSequence text) {
            if (TextUtils.isEmpty(text)) {
                Log.w(TAG, "setText: text is null");
                return;
            }
            TextView textView = getView(id);
            textView.setText(text);
        }

        public void setTextSize(@IdRes int id, int size) {
            TextView textView = getView(id);
            textView.setTextSize(size);
        }

        public void setChecked(@IdRes int id, boolean isChecked) {
            CheckBox box = getView(id);
            box.setChecked(isChecked);
        }

        public void setSelected(@IdRes int id, boolean isSelected) {
            View view = getView(id);
            view.setSelected(isSelected);
        }

        public void setVisibility(@IdRes int id, int visibility) {
            View view = getView(id);
            view.setVisibility(visibility);
        }

        public void setOnClickListener(@IdRes int id, View.OnClickListener listener) {
            View view = getView(id);
            view.setOnClickListener(listener);
        }

        public void setOnTouchListewner(@IdRes int id, View.OnTouchListener listener) {
            View view = getView(id);
            view.setOnTouchListener(listener);
        }

        public void setTextColor(@IdRes int id, String color) {
            if (TextUtils.isEmpty(color)) {
                Log.w(TAG, "setTextColor: color is null");
                return;
            }
            TextView textView = getView(id);
            textView.setTextColor(Color.parseColor(color));
        }

        public void setTextColor(@IdRes int id, @ColorRes int color) {
            TextView textView = getView(id);
            textView.setTextColor(textView.getResources().getColor(color));
        }

        public void setFontIcon(@IdRes int id, String icon) {
            FontIconView view = getView(id);
            view.setIcon(icon);
        }

        public void setBackgroundColor(@IdRes int id, String color) {
            if (TextUtils.isEmpty(color)) {
                Log.w(TAG, "setTextColor: color is null");
                return;
            }
            View view = getView(id);
            view.setBackgroundColor(Color.parseColor(color));
        }

        public void setBackground(@IdRes int id, Drawable drawable) {
            if (drawable == null) {
                Log.w(TAG, "setBackground: drawable is null");
                return;
            }
            View view = getView(id);
            view.setBackground(drawable);
        }
    }
}
