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
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.tv.pro_message.R;
import com.cheerslife.ui.view.FontIconView;

import java.util.List;

import io.realm.OrderedRealmCollection;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class IOTMessageAdapter extends  RecyclerView.Adapter  {

    private static final String TAG = "IOTMessageAdapter";
    List<P_IOTMessagePojo> data;
    public IOTMessageAdapter(@Nullable List<P_IOTMessagePojo> data) {
        this.data=data;
    }
    @Override
    public int getItemCount() {
        return data.size();
    }
    @NonNull
    @Override
    public IOTMessageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.msg_message_iot_message_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int i) {
        P_IOTMessagePojo item = data.get(i);
        if (item == null) {
            Log.w(TAG, "onBindViewHolder: the item is null, return");
            return;
        }
        ((ViewHolder)holder).msgIcon.setIcon(item.getIcon());
        ((ViewHolder)holder).msgTime.setText(dateFormat(item.getTime(), "HH:mm yyyy/M/d"));
        setTitle(((ViewHolder)holder), item);
    }

    private void setTitle(@NonNull ViewHolder holder, P_IOTMessagePojo item) {
        String bedNo = item.getBedNo();
        String title = item.getTitle();
        if (!TextUtils.isEmpty(bedNo)) {
            String bed = bedNo + "床";
            int index = title.indexOf(bed);
            if (index != -1) {
                Spannable spannable = new SpannableStringBuilder(title);
                int endIndex = index + bed.length() - 1;
                spannable.setSpan(new AbsoluteSizeSpan(holder.getResources().getDimensionPixelSize(R.dimen.dimen_for_sp_22_px)), index, endIndex, SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.msgTitle.setText(spannable);
            }
        }
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private FontIconView msgIcon;
        private TextView msgTitle;
        private TextView msgTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            msgIcon = itemView.findViewById(R.id.msg_icon);
            msgTitle = itemView.findViewById(R.id.msg_title);
            msgTime = itemView.findViewById(R.id.msg_time);
        }

        public Resources getResources() {
            return itemView.getResources();
        }
    }
}
