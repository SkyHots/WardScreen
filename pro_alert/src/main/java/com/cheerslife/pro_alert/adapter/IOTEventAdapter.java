package com.cheerslife.pro_alert.adapter;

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

import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.pro_alert.R;
import com.cheerslife.ui.view.FontIconView;

import static android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
import static com.cheerslife.utils.api.TimeUtils.dateFormat;

public class IOTEventAdapter extends AbsDelegateAdapter<P_IOTMessagePojo, IOTEventAdapter.ViewHolder> {
    private static final String TAG = "IOTEventAdapter";

    @Override
    public boolean isAvailable(P_IOTMessagePojo entity) {
        return true;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.alert_event_item, parent, false));
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, P_IOTMessagePojo entity, int position) {
        super.onBindViewHolder(holder, entity, position);
        if (entity == null) {
            Log.w(TAG, "onBindViewHolder: the entity is null");
            return;
        }
        setAlertContainerBgColor(holder);
        String icon = entity.getIcon();
        if (TextUtils.isEmpty(icon)) {
            holder.alertIcon.setVisibility(View.GONE);
        } else {
            holder.alertIcon.setVisibility(View.VISIBLE);
            holder.alertIcon.setIcon(icon);
        }
        setTitle(holder, entity);
        holder.alertContent.setVisibility(View.GONE);
        holder.alertTime.setText(dateFormat(entity.getTime(), "HH:mm  yyyy/M/d"));
    }

    private void setAlertContainerBgColor(@NonNull ViewHolder holder) {
        int color = holder.getResources().getColor(R.color.alert_7b_blue);
        holder.alertContainer.setBackgroundColor(color);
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
                spannable.setSpan(new AbsoluteSizeSpan(
                                holder.getResources().getDimensionPixelSize(R.dimen.dimen_for_sp_30_px)),
                        index, endIndex, SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.alertTitle.setText(spannable);
            }
        }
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
