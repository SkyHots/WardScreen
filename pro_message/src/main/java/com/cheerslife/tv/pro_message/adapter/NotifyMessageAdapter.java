package com.cheerslife.tv.pro_message.adapter;

import android.content.res.Resources;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.tv.pro_internet_things.R;
import com.cheerslife.ui.view.FontIconView;

import io.realm.OrderedRealmCollection;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class NotifyMessageAdapter extends RealmRecyclerViewAdapter<P_NotifyMessagePojo, NotifyMessageAdapter.ViewHolder> {

    private static final String TAG = "IOTMessageAdapter";
    private int opened = -1, lastOpened = -1;

    public NotifyMessageAdapter(@Nullable OrderedRealmCollection<P_NotifyMessagePojo> data) {
        super(data, true, true);
    }

    @NonNull
    @Override
    public NotifyMessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.msg_message_notify_message_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotifyMessageAdapter.ViewHolder holder, int i) {
        P_NotifyMessagePojo item = getItem(i);
        if (item == null) {
            Log.w(TAG, "onBindViewHolder: the item is null, return");
            return;
        }
        setTitle(holder, item);
        holder.msgContent.setText(item.getContent());
        holder.msgFrom.setText(item.getFrom());
        holder.msgFrom.setTextColor(item.getColor());
        holder.msgTime.setText(dateFormat(item.getTime(), "HH:mm yyyy/M/d"));
        if (opened == i) {
            holder.msgContent.setVisibility(View.VISIBLE);
            holder.msgArrow.setRotation(90f);
        } else {
            holder.msgContent.setVisibility(View.GONE);
            holder.msgArrow.setRotation(0f);
        }
        holder.itemView.setOnClickListener(v -> {
            if (opened == holder.getAdapterPosition()) {
                return;
            }
            lastOpened = opened;
            opened = holder.getAdapterPosition();
            notifyItemChanged(opened);
            notifyItemChanged(lastOpened);
        });
    }

    private void setTitle(@NonNull ViewHolder holder, P_NotifyMessagePojo item) {
        holder.msgTitle.setText(item.getTitle());
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private FontIconView msgArrow;
        private TextView msgTitle;
        private TextView msgContent;
        private TextView msgFrom;
        private TextView msgTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            msgArrow = itemView.findViewById(R.id.msg_arrow);
            msgTitle = itemView.findViewById(R.id.msg_title);
            msgFrom = itemView.findViewById(R.id.msg_from);
            msgContent = itemView.findViewById(R.id.msg_content);
            msgTime = itemView.findViewById(R.id.msg_time);
        }

        public Resources getResources() {
            return itemView.getResources();
        }
    }
}
