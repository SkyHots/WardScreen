package com.cheerslife.pro_alert.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.pro_alert.R;
import com.cheerslife.ui.view.FontIconView;

import static com.cheerslife.utils.api.TimeUtils.dateFormat;


public class NotifyEventAdapter extends AbsDelegateAdapter<P_NotifyMessagePojo, NotifyEventAdapter.ViewHolder> {
    private static final String TAG = "NotifyEventAdapter";

    @Override
    public boolean isAvailable(P_NotifyMessagePojo entity) {
        return true;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.alert_event_item, parent, false));
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, P_NotifyMessagePojo entity, int position) {
        super.onBindViewHolder(holder, entity, position);
        if (entity == null) {
            Log.w(TAG, "onBindViewHolder: the entity is null");
            return;
        }
        setAlertContainerBgColor(holder);
        holder.alertIcon.setVisibility(View.GONE);
        holder.alertTitle.setText(entity.getTitle());
        holder.alertContent.setText(entity.getContent());
        holder.alertContent.setVisibility(View.VISIBLE);
        holder.alertTime.setText(dateFormat(entity.getTime(), "HH:mm  yyyy/M/d"));
    }

    private void setAlertContainerBgColor(@NonNull ViewHolder holder) {
        int color = holder.getResources().getColor(R.color.alert_7b_blue);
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
