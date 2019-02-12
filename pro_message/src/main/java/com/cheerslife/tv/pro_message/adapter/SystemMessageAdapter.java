package com.cheerslife.tv.pro_message.adapter;

import android.content.res.Resources;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.tv.pro_message.R;
import com.cheerslife.ui.view.FontIconView;

import java.util.List;

import io.realm.OrderedRealmCollection;

import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class SystemMessageAdapter extends RecyclerView.Adapter {

    private static final String TAG = "IOTMessageAdapter";
    List<P_SystemMessagePojo> data;

    public SystemMessageAdapter(@Nullable List<P_SystemMessagePojo> data) {
        this.data = data;
    }
    @Override
    public int getItemCount() {
        return data.size();
    }
    @NonNull
    @Override
    public SystemMessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.msg_message_system_message_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int i) {
        P_SystemMessagePojo item = data.get(i);
        if (item == null) {
            Log.w(TAG, "onBindViewHolder: the item is null, return");
            return;
        }
        setTitle((ViewHolder)holder, item);
//        holder.msgContent.setText(item.getContent());
        ((ViewHolder)holder).msgTime.setText(dateFormat(item.getTime(), "HH:mm yyyy/M/d"));
    }

    private void setTitle(@NonNull ViewHolder holder, P_SystemMessagePojo item) {
        holder.msgTitle.setText(item.getTitle());
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private FontIconView msgArrow;
        private TextView msgTitle;
        private TextView msgContent;
        private TextView msgTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            msgArrow = itemView.findViewById(R.id.msg_arrow);
            msgTitle = itemView.findViewById(R.id.msg_title);
//            msgContent = itemView.findViewById(R.id.msg_content);
            msgTime = itemView.findViewById(R.id.msg_time);
        }

        public Resources getResources() {
            return itemView.getResources();
        }
    }
}
