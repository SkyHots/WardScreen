package com.cheerslife.pro_alert.adapter;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.cheerslife.pro_alert.R;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;

public class SOSEventAdapter extends AbsDelegateAdapter<CallEventEntity, SOSEventAdapter.ViewHolder> {
    private static final String TAG = "SOSEventAdapter";

    @Override
    public boolean isAvailable(CallEventEntity entity) {
        CallEventHeaderEntity header = entity.getHeader();
        if (header == null) {
            return false;
        }
        if (header.getActionType() != 1) {
            return false;
        }
        return header.getMessageType() == 5 || header.getMessageType() == 6;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.alert_sos_item, parent, false));
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, CallEventEntity entity, int position) {
        super.onBindViewHolder(holder, entity, position);
        if (entity == null || entity.getBody() == null) {
            Log.w(TAG, "onBindViewHolder: the entity is null");
            return;
        }
        holder.alertContent.setText(holder.getResources().getString(R.string.alert_sos_call_content, entity.getBody().getWardName()));
    }

    class ViewHolder extends BaseViewHolder {
        private View itemContainer;
        private TextView alertContent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemContainer = itemView.findViewById(R.id.item_container);
            alertContent = itemView.findViewById(R.id.alert_content);
        }
    }
}
