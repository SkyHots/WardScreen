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
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.tv.pro_internet_things.R;
import com.cheerslife.ui.view.FontIconView;

import io.realm.OrderedRealmCollection;

import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class SystemMessageAdapter extends RealmRecyclerViewAdapter<P_SystemMessagePojo, SystemMessageAdapter.ViewHolder> {

    private static final String TAG = "IOTMessageAdapter";

    public SystemMessageAdapter(@Nullable OrderedRealmCollection<P_SystemMessagePojo> data) {
        super(data, true, true);
    }

    @NonNull
    @Override
    public SystemMessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.msg_message_system_message_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SystemMessageAdapter.ViewHolder holder, int i) {
        P_SystemMessagePojo item = getItem(i);
        if (item == null) {
            Log.w(TAG, "onBindViewHolder: the item is null, return");
            return;
        }
        setTitle(holder, item);
        holder.msgContent.setText(item.getContent());
        holder.msgTime.setText(dateFormat(item.getTime(), "HH:mm yyyy/M/d"));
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
            msgContent = itemView.findViewById(R.id.msg_content);
            msgTime = itemView.findViewById(R.id.msg_time);
        }

        public Resources getResources() {
            return itemView.getResources();
        }
    }
}
