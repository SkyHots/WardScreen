package com.cheerslife.pro_alert;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import com.cheerslife.lib_common.adapter.ManagerAdapter;
import com.cheerslife.lib_common.adapter.MonitorArrayList;
import com.cheerslife.lib_common.dialog.DialogDismissEvent;
import com.cheerslife.lib_common.dialog.DialogShowEvent;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.pro_alert.adapter.CallEventAdapter;
import com.cheerslife.pro_alert.adapter.IOTEventAdapter;
import com.cheerslife.pro_alert.adapter.NotifyEventAdapter;
import com.cheerslife.pro_alert.adapter.NurseEventAdapter;
import com.cheerslife.pro_alert.adapter.SOSEventAdapter;
import com.cheerslife.pro_alert.adapter.SystemEventAdapter;
import com.cheerslife.pro_alert.dialog.CenterAlertDialog;
import com.cheerslife.pro_alert.entity.CallEventEntity;
import com.cheerslife.pro_alert.eventobserver.IIOTEvent;
import com.cheerslife.pro_alert.eventobserver.INotifyEvent;
import com.cheerslife.pro_alert.eventobserver.INurseEvent;
import com.cheerslife.pro_alert.eventobserver.ISystemEvent;
import com.cheerslife.pro_alert.subscriber.ICallEventListener;
import com.cheerslife.pro_alert.view.ClickThroughRecyclerView;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import static android.widget.LinearLayout.VERTICAL;
import static com.cheerslife.utils.api.RecyclerViewUtil.generateDividerItemDecoration;

class WindowViewHolder implements ICallEventListener, INurseEvent, IIOTEvent, INotifyEvent, ISystemEvent {
    private static final String TAG = "WindowViewHolder";
    private View mRootView;
    private ClickThroughRecyclerView alertList;
    private ManagerAdapter adapter;

    private WindowManager mWindowManager;

    private CenterAlertDialog dialog;

    WindowViewHolder(Context context) {
        mRootView = LayoutInflater.from(context).inflate(R.layout.alert_alert_list_layout, null);
        Log.d(TAG, "WindowViewHolder1: " + mRootView.getParent());
        init(context);
//        addView();
        mWindowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        dialog = new CenterAlertDialog(context);
    }

    private void addView() {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.height = 1080;
        params.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
        params.format = PixelFormat.RGBA_8888;
        params.gravity = Gravity.TOP | Gravity.START;
//        params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        params.x = 0;
        params.y = 0;

        params.flags = WindowManager.LayoutParams.FLAG_FULLSCREEN;
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
//        mRootView.setSystemUiVisibility(uiOptions);
        mWindowManager.addView(mRootView, params);
    }

    private void init(Context context) {
        EventUtils.regist(this);
        initView(context);
        initAdapter();
        initListener();
    }

    private void initListener() {
        adapter.getData().setOnArraySizeChangedListener(new MonitorArrayList.OnArraySizeChangeListener() {
            @Override
            public void onSizeChanged(int size) {
                if (!hasWindowsAdded()) {
                    addView();
                }
            }

            @Override
            public void onListEmpty() {
                removeWindow();
            }
        });
    }

    private void removeWindow() {
        Log.d(TAG, "removeWindow: ");
        mWindowManager.removeView(mRootView);
    }

    private boolean hasWindowsAdded() {
        return mRootView.getParent() != null;
    }

    private void initView(Context context) {
        alertList = mRootView.findViewById(R.id.alert_list);
        alertList.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        GradientDrawable drawable = (GradientDrawable) context.getResources().getDrawable(R.drawable.alert_transparent_drawable);
        int offset = context.getResources().getDimensionPixelOffset(R.dimen.dimen_5_px);
        drawable.setSize(offset, offset);
        alertList.addItemDecoration(generateDividerItemDecoration(context, VERTICAL, drawable));
    }

    private void initAdapter() {
        adapter = new ManagerAdapter();
        CallEventAdapter callEventAdapter = new CallEventAdapter();
        SOSEventAdapter sosEventAdapter = new SOSEventAdapter();
        IOTEventAdapter iotEventAdapter = new IOTEventAdapter();
        NurseEventAdapter nurseEventAdapter = new NurseEventAdapter();
        NotifyEventAdapter notifyEventAdapter = new NotifyEventAdapter();
        SystemEventAdapter systemEventAdapter = new SystemEventAdapter();
        adapter.addDelegate(callEventAdapter);
        adapter.addDelegate(sosEventAdapter);
        adapter.addDelegate(iotEventAdapter);
        adapter.addDelegate(nurseEventAdapter);
        adapter.addDelegate(notifyEventAdapter);
        adapter.addDelegate(systemEventAdapter);

        iotEventAdapter.setOnItemClickListener(this::onItemClicked);
        nurseEventAdapter.setOnItemClickListener(this::onItemClicked);
        notifyEventAdapter.setOnItemClickListener(this::onItemClicked);
        systemEventAdapter.setOnItemClickListener(this::onItemClicked);

        alertList.setAdapter(adapter);
    }

    private void onItemClicked(RecyclerView.ViewHolder holder, Object pojo) {
        View cancel = holder.itemView.findViewById(R.id.alert_cancel);
        cancel.setOnClickListener(v -> adapter.remove(pojo));
        cancel.setVisibility(cancel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onNewCallEnter(CallEventEntity event) {
        adapter.append(0, event);
        alertList.scrollToPosition(0);
        dialog.showAlert(event);
    }

    @Override
    public void onCallRepeat(CallEventEntity event) {
        adapter.makeItemTop(event);
        dialog.showAlert(event);
    }

    @Override
    public void onCallCancel(CallEventEntity event) {
        adapter.remove(event);
        dialog.tryDismissAlert(event);
    }

    @Override
    public void onCallTypeChanged(CallEventEntity event) {
        adapter.update(event);
    }

    private Activity mActivity;

    @SuppressLint("ClickableViewAccessibility")
    void forwardTouchEvent(Activity activity) {
        mActivity = activity;
        alertList.setOnTouchListener((v, event) -> {
            Log.d(TAG, "WindowViewHolder2: " + mRootView.getParent());
            if (activity != null) {
//                WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) mRootView.getLayoutParams();
//                layoutParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
//                mRootView.setLayoutParams(layoutParams);
                event.setLocation(event.getRawX(), event.getRawY());
                return activity.dispatchTouchEvent(event);
            } else {
                mActivity = null;
//                WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) mRootView.getLayoutParams();
//                layoutParams.type = WindowManager.LayoutParams.TYPE_TOAST;
//                mRootView.setLayoutParams(layoutParams);
                return false;
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onDialogShow(DialogShowEvent dialogShowEvent) {
        Dialog dialog = dialogShowEvent.getDialog();
        alertList.setOnTouchListener((v, event) -> {
            Log.d(TAG, "WindowViewHolder2: " + mRootView.getParent());
            if (dialog != null) {
                return dialog.dispatchTouchEvent(event);
            }
            return false;
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    public void onDialogDismiss(DialogDismissEvent dialogDismissEvent) {
        alertList.setOnTouchListener((v, event) -> {
            Log.d(TAG, "WindowViewHolder2: " + mRootView.getParent());
            if (mActivity != null) {
                return mActivity.dispatchTouchEvent(event);
            }
            return false;
        });
    }

    void release() {
        EventUtils.unregist(this);
    }

    @Override
    public void onNewIOTMessageEnter(List<P_IOTMessagePojo> messages) {
        adapter.appendAll(0, messages);
    }

    @Override
    public void onIOTMessageCancel(List<P_IOTMessagePojo> messages) {
        adapter.removeAll(messages);

    }

    @Override
    public void onNewNotifyMessageEnter(List<P_NotifyMessagePojo> messages) {
        adapter.appendAll(0, messages);
    }

    @Override
    public void onNotifyMessageCancel(List<P_NotifyMessagePojo> messages) {
        adapter.removeAll(messages);
    }

    @Override
    public void onNewNurseMessageEnter(List<P_NurseMessagePojo> messages) {
        adapter.appendAll(0, messages);
    }

    @Override
    public void onNurseMessageCancel(List<P_NurseMessagePojo> messages) {
        adapter.removeAll(messages);
    }

    @Override
    public void onNewSystemMessageEnter(List<P_SystemMessagePojo> messages) {
        adapter.appendAll(0, messages);
    }

    @Override
    public void onSystemMessageCancel(List<P_SystemMessagePojo> messages) {
        adapter.removeAll(messages);
    }

}
