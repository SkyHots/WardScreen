package com.cheerslife.pro_alert.dialog;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.cheerslife.pro_alert.R;
import com.cheerslife.pro_alert.entity.CallEventBodyEntity;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.entity.CallEventHeaderEntity;

public class SOSViewHolder implements IViewHolder<CallEventEntity> {
    private static final String TAG = "SOSViewHolder";
    static final String SOS_KEY = "SOSViewHolder";
    private Context context;
    private View mRootView;
    private TextView alertText;

    @Override
    public void showView(Dialog dialog) {
        dialog.setContentView(mRootView);
    }

    @Override
    public void initView(Context context) {
        this.context = context;
        mRootView = LayoutInflater.from(context).inflate(R.layout.alert_center_alert_sos, null, false);
        alertText = mRootView.findViewById(R.id.alert_content);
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
        return isSOSCallEvent(header);
    }

    private boolean isCallEvent(CallEventHeaderEntity header) {
        return header.getActionType() == 1;
    }

    private boolean isSOSCallEvent(CallEventHeaderEntity header) {
        return header.getMessageType() == 5
                || header.getMessageType() == 6;
    }

    @Override
    public void bindView(CallEventEntity entity) {
        CallEventBodyEntity body = entity.getBody();
        if (body == null) {
            Log.w(TAG, "bindView: the body is null");
            return;
        }
        alertText.setText(context.getString(R.string.alert_sos_alert_text, body.getWardName()));
    }
}
