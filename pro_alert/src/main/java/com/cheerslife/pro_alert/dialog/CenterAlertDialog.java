package com.cheerslife.pro_alert.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Window;
import android.view.WindowManager;

import com.cheerslife.pro_alert.R;
import com.cheerslife.pro_alert.entity.CallEventEntity;

import java.util.HashMap;
import java.util.Map;

public class CenterAlertDialog extends Dialog {
    private static final String TAG = "CenterAlertDialog";
    private Map<String, IViewHolder<CallEventEntity>> mViewHolderMap = new HashMap<>();
    private CallEventEntity eventEntity;

    public CenterAlertDialog(Context context) {
        this(context, R.style.alert_CenterAlertDialogStyle);
        initViewHolder();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        dismiss();
        return super.onTouchEvent(event);
    }

    public CenterAlertDialog(Context context, int themeResId) {
        super(context, themeResId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setWindSize();
    }

    private void setWindSize() {
        Window window = getWindow();
        if (window != null) {
            window.setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
            attributes.height = getContext().getResources().getDimensionPixelOffset(R.dimen.dimen_260_px);
            attributes.horizontalMargin = 0;
            window.setAttributes(attributes);
        }
    }

    public void showAlert(CallEventEntity entity) {
        for (IViewHolder<CallEventEntity> iViewHolder : mViewHolderMap.values()) {
            if (iViewHolder.isAvailable(entity)) {
                iViewHolder.bindView(entity);
                eventEntity = entity;
                iViewHolder.showView(this);
                if (!isShowing()) {
                    show();
                }
                return;
            }
        }
    }

    public void tryDismissAlert(CallEventEntity entity) {
        if (this.eventEntity == null) {
            dismiss();
        }else{
            if (!this.eventEntity.equals(entity)) {
                Log.w(TAG, "tryDismissAlert: the event don't matching this event");
                return;
            }
            dismiss();
        }
    }

    private void initViewHolder() {
        IViewHolder<CallEventEntity> sosViewHolder = new SOSViewHolder();
        sosViewHolder.initView(getContext());
        IViewHolder<CallEventEntity> normalViewHolder = new NormalViewHolder();
        normalViewHolder.initView(getContext());
        mViewHolderMap.put(SOSViewHolder.SOS_KEY, sosViewHolder);
        mViewHolderMap.put(NormalViewHolder.NORMAL_KEY, normalViewHolder);
    }
}
