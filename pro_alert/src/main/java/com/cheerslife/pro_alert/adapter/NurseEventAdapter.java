package com.cheerslife.pro_alert.adapter;

import android.graphics.drawable.GradientDrawable;
import android.support.annotation.NonNull;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.pro_alert.R;
import com.cheerslife.ui.view.FontIconView;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class NurseEventAdapter extends AbsDelegateAdapter<P_NurseMessagePojo, NurseEventAdapter.ViewHolder> {
    private static final String TAG = "NurseEventAdapter";

    @Override
    public boolean isAvailable(P_NurseMessagePojo entity) {
        return true;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.alert_event_item, parent, false));
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, P_NurseMessagePojo entity, int position) {
        super.onBindViewHolder(holder, entity, position);
        if (entity == null) {
            Log.w(TAG, "onBindViewHolder: the entity is null");
            return;
        }
        P_NurseMessagePojo.NurseMessageType type = entity.getType();
        setTitle(holder, entity);
        holder.alertIcon.setText(type.getText());
        setAlertContainerBgColor(holder, type);
        setIconBg(holder, type);
        setContent(holder, entity);
        setTime(holder, entity);
    }

    private void setTime(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        holder.alertTime.setText(dateFormat(entity.getTime(), "HH:mm yyyy/M/d"));
    }

    private void setContent(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        String msgContent = entity.getContent();
        if (TextUtils.isEmpty(msgContent)) {
            holder.alertContent.setVisibility(View.GONE);
        } else {
            holder.alertContent.setVisibility(View.VISIBLE);
            holder.alertContent.setText(msgContent);
        }
    }

    private void setTitle(@NonNull ViewHolder holder, P_NurseMessagePojo entity) {
        String bedNo = entity.getBedNo();
        String title = entity.getTitle();
        if (!TextUtils.isEmpty(bedNo)) {
            String bed = bedNo + "床";
            int index = title.indexOf(bed);
            if (index != -1) {
                Spannable spannable = new SpannableStringBuilder(title);
                int endIndex = index + bed.length() - 1;
                spannable.setSpan(new AbsoluteSizeSpan(holder.getResources().getDimensionPixelSize(R.dimen.dimen_for_sp_22_px)), index, endIndex, SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.alertTitle.setText(spannable);

            }
        }
    }

    private void setIconBg(@NonNull ViewHolder holder, P_NurseMessagePojo.NurseMessageType type) {
        GradientDrawable drawable = (GradientDrawable) holder.getResources().getDrawable(R.drawable.alert_message_icon_bg);
        drawable.setColor(type.getColor());
        holder.alertIcon.setBackground(drawable);
    }

    private void setAlertContainerBgColor(@NonNull ViewHolder holder, P_NurseMessagePojo.NurseMessageType type) {
        int color;
        if (type == P_NurseMessagePojo.NurseMessageType.ALARM) {
            color = holder.getResources().getColor(R.color.alert_fa_orange);
        } else {
            color = holder.getResources().getColor(R.color.alert_7b_blue);
        }
        holder.alertContainer.setBackgroundColor(color);
    }

    public class ViewHolder extends BaseViewHolder {

        private View alertContainer;
        private FontIconView alertIcon;
        private TextView alertTitle;
        private TextView alertContent;
        private TextView alertTime;
        private FontIconView alertCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            alertContainer = itemView.findViewById(R.id.item_container);
            alertIcon = itemView.findViewById(R.id.icon);
            alertTitle = itemView.findViewById(R.id.alert_title);
            alertContent = itemView.findViewById(R.id.alert_content);
            alertTime = itemView.findViewById(R.id.alert_time);
            alertCancel = itemView.findViewById(R.id.alert_cancel);
        }
    }
}
