package com.cheerslife.tv.pro_message.adapter;

import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.lib_common.adapter.RealmRecyclerViewAdapter;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.tv.pro_message.R;
import com.cheerslife.ui.view.FontIconView;

import java.util.List;

import io.realm.OrderedRealmCollection;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class NurseMessageAdapter extends  RecyclerView.Adapter {
    private static final String TAG = "NurseMessageAdapter";
    List<P_NurseMessagePojo> data;
    public NurseMessageAdapter(@Nullable List<P_NurseMessagePojo> data) {
        this.data = data;
    }
    @Override
    public int getItemCount() {
        return data.size();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.msg_message_nurse_message_item, viewGroup, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int i) {
        ViewHolder holder= (ViewHolder) viewHolder;
        P_NurseMessagePojo entity = data.get(i);
        if (entity == null) {
            return;
        }
        P_NurseMessagePojo.NurseMessageType type = entity.getType();
        setTitle(holder, entity);
        holder.msgIcon.setIcon(type.getText());
        setIconBg(holder, type);
        setContent(holder, entity);
        setTime(holder, entity);
    }

    private void setTime(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        holder.msgTime.setText(dateFormat(entity.getTime(), "HH:mm yyyy/M/d"));
    }

    private void setContent(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        String msgContent = entity.getContent();
        if (TextUtils.isEmpty(msgContent)) {
            holder.msgContent.setVisibility(View.GONE);
        } else {
            holder.msgContent.setVisibility(View.VISIBLE);
            holder.msgContent.setText(msgContent);
        }
    }

    private void setTitle(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        String bedNo = entity.getBedNo();
        String title = entity.getTitle();
        if (!TextUtils.isEmpty(bedNo)) {
            int index = title.indexOf(bedNo);
            if (index != -1) {
                Spannable spannable = new SpannableStringBuilder(title);
                int endIndex = index + bedNo.length();
                spannable.setSpan(new RelativeSizeSpan(1.5f),
                        index, endIndex, SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.msgTitle.setText(spannable);

            }
        }
    }

    private void setIconBg(@NonNull ViewHolder holder, P_NurseMessagePojo.NurseMessageType type) {
        GradientDrawable drawable = (GradientDrawable) holder.getResources().getDrawable(R.drawable.msg_message_icon_bg);
        drawable.setColor(type.getColor());
        holder.msgIconBg.setBackground(drawable);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private FontIconView msgIcon;
        private View msgIconBg;
        private TextView msgTitle;
        private TextView msgContent;
        private TextView msgTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            msgIcon = itemView.findViewById(R.id.msg_icon_text);
            msgIconBg = itemView.findViewById(R.id.msg_icon_bg);
            msgTitle = itemView.findViewById(R.id.msg_title);
            msgContent = itemView.findViewById(R.id.msg_content);
            msgTime = itemView.findViewById(R.id.msg_time);
        }

        public Resources getResources() {
            return itemView.getResources();
        }
    }
}
