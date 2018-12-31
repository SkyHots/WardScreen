package com.cheerslife.pro_alert.dialog;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.cheerslife.pro_alert.CallHelpTypeCons;
import com.cheerslife.pro_alert.R;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;
import com.cheerslife.ui.view.FontIconView;

public class NormalViewHolder implements IViewHolder<CallEventEntity> {
    private static final String TAG = "NormalViewHolder";
    static final String NORMAL_KEY = "NormalViewHolder";
    private FontIconView alertIcon;
    private TextView alertName;
    private TextView alertType;
    private View mRootView;
    private View alertContainer;
    private Context context;

    @Override
    public void showView(Dialog dialog) {
        dialog.setContentView(mRootView);
    }

    @Override
    public void initView(Context context) {
        this.context = context;
        mRootView = LayoutInflater.from(context).inflate(R.layout.alert_center_alert_normal, null, false);
        alertIcon = mRootView.findViewById(R.id.alert_icon);
        alertName = mRootView.findViewById(R.id.alert_name);
        alertType = mRootView.findViewById(R.id.alert_type);
        alertContainer = mRootView.findViewById(R.id.alert_container);
    }

    @Override
    public boolean isAvailable(CallEventEntity entity) {
        if (entity == null) {
            return false;
        }
        CallEventHeaderEntity header = entity.getHeader();
        if (header == null) {
            return false;
        }
        if (!isCallEvent(header)) {
            return false;
        }
        return isNormalCallEvent(header);
    }

    private boolean isCallEvent(CallEventHeaderEntity header) {
        return header.getActionType() == 1;
    }

    private boolean isNormalCallEvent(CallEventHeaderEntity header) {
        return header.getMessageType() == 1
                || header.getMessageType() == 2
                || header.getMessageType() == 3
                || header.getMessageType() == 4;
    }

    private void setCallHelpType(CallEventBodyEntity body) {
        CallHelpTypeCons callHelpType = body.getCallHelpType();
        if (TextUtils.isEmpty(callHelpType.icon())) {
            alertIcon.setVisibility(View.GONE);
            alertType.setVisibility(View.GONE);
        } else {
            alertIcon.setVisibility(View.VISIBLE);
            alertType.setVisibility(View.VISIBLE);
            alertIcon.setIcon(callHelpType.icon());
            alertType.setText(callHelpType.text());
            alertContainer.setBackgroundColor(callHelpType.color());
        }
    }

    @Override
    public void bindView(CallEventEntity entity) {
        CallEventBodyEntity body = entity.getBody();
        if (body == null) {
            Log.w(TAG, "bindView: the body is null");
            return;
        }
        setCallHelpType(body);
        alertName.setText(context.getString(R.string.alert_call_content, body.getBedNo()));
    }
}
