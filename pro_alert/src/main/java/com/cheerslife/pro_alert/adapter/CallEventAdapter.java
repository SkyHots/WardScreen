package com.cheerslife.pro_alert.adapter;

import android.graphics.Color;
import android.support.annotation.NonNull;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.cheerslife.lib_common.adapter.ManagerAdapter;
import com.cheerslife.lib_common.rabbit.RabbitMQManager;
import com.cheerslife.plat.Plat;
import com.cheerslife.pro_alert.CallHelpTypeCons;
import com.cheerslife.pro_alert.R;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.ui.view.FontIconView;
import com.cheerslife.ui.view.IconTextView;
import com.cheerslife.utils.api.DisplayUtils;

import static com.cheerslife.pro_alert.CallHelpTypeCons.NONE;

public class CallEventAdapter extends AbsDelegateAdapter<CallEventEntity, CallEventAdapter.ViewHolder> {
    private static final String TAG = "CallEventAdapter";

    @Override
    public boolean isAvailable(CallEventEntity entity) {
        CallEventHeaderEntity header = entity.getHeader();
        if (header == null) {
            return false;
        }
        if (header.getActionType() != 1) {
            return false;
        }
        return header.getMessageType() == 1
                || header.getMessageType() == 2
                || header.getMessageType() == 3
                || header.getMessageType() == 4;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.alert_call_item, parent, false));
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, CallEventEntity entity, int position) {
        super.onBindViewHolder(holder, entity, position);
        if (entity == null || entity.getBody() == null) {
            Log.w(TAG, "onBindViewHolder: the entity is null");
            return;
        }
        CallEventBodyEntity body = entity.getBody();
        CallHelpTypeCons callHelpType = body.getCallHelpType();
        if (callHelpType == NONE) {
            holder.iconView.setVisibility(View.GONE);
            holder.itemType.setVisibility(View.GONE);
            setBackground(holder, body.getBedNo());
        } else {
            holder.iconView.setVisibility(View.VISIBLE);
            holder.itemType.setVisibility(View.VISIBLE);
            setIcon(holder, callHelpType);
            setCallType(holder, callHelpType);
            setBackground(holder, callHelpType);
        }
        holder.itemAlert.setText(holder.getResources().getString(R.string.alert_call_content, body.getBedNo()));
        holder.alert_del.setOnClickListener(view -> {
            ((ManagerAdapter) manageAdapter).remove(entity);
            CallEventHeaderEntity header = entity.getHeader();
            header.setMessageType(2);
            entity.setHeader(header);
            RabbitMQManager.getInstance().publish(entity, "CallControl." + Plat.OFFICEID + "." + Plat.WARDID + ".#");
        });

    }

    private void setBackground(ViewHolder holder, String bedNo) {
        /*int color;
        int defaultColor = Color.BLUE;
        if (TextUtils.isEmpty(bedNo)) {
            color = defaultColor;
            holder.itemContainer.setBackgroundColor(color);
            return;
        }
        P_Patient patient = Plat.getRealm().where(P_Patient.class).equalTo("BedNO", bedNo).findFirst();
        if (patient == null) {
            color = defaultColor;
            holder.itemContainer.setBackgroundColor(color);
            return;
        }
        try {
            color = Color.parseColor(patient.getLevelColor());
        } catch (Exception e) {
            color = defaultColor;
        }
        holder.itemContainer.setBackgroundColor(color);*/
        holder.itemContainer.setBackgroundColor(Color.parseColor("#0086CD"));
    }

    private void setBackground(ViewHolder holder, CallHelpTypeCons callHelpType) {
        //        holder.itemContainer.setBackgroundColor(callHelpType.color());
        holder.itemContainer.setBackgroundColor(Color.parseColor("#0086CD"));
    }

    private void setCallType(ViewHolder holder, CallHelpTypeCons callHelpType) {
        if (TextUtils.isEmpty(callHelpType.text())) {
            holder.itemType.setVisibility(View.GONE);
        } else {
            holder.itemType.setVisibility(View.VISIBLE);
            holder.itemType.setText(callHelpType.text());
        }
    }

    private void setIcon(ViewHolder holder, CallHelpTypeCons callHelpType) {
        if (TextUtils.isEmpty(callHelpType.icon())) {
            holder.iconView.setVisibility(View.GONE);
        } else {
            holder.iconView.setIcon(callHelpType.icon());
        }
    }

    public class ViewHolder extends BaseViewHolder {
        private View itemContainer;
        private TextView itemAlert;
        private TextView itemType;
        private FontIconView iconView;
        private IconTextView alert_del;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemContainer = itemView.findViewById(R.id.item_container);
            itemContainer.setLayoutParams(new LinearLayout.LayoutParams(DisplayUtils.getScreenWidthPixels(itemView.getContext()),
                    DisplayUtils.getScreenHeightPixels(itemView.getContext()) + ((int) DisplayUtils.getActionBarHeight(itemView.getContext()) + 1)));
            itemAlert = itemView.findViewById(R.id.alert_name);
            itemType = itemView.findViewById(R.id.alert_type);
            iconView = itemView.findViewById(R.id.icon);
            alert_del = itemView.findViewById(R.id.alert_del);
        }
    }
}
