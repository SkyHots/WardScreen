package com.cheerslife.pro_alert;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;

import com.cheerslife.lib_common.adapter.ManagerAdapter;
import com.cheerslife.lib_common.adapter.MonitorArrayList;
import com.cheerslife.lib_common.dialog.DialogDismissEvent;
import com.cheerslife.lib_common.dialog.DialogShowEvent;
import com.cheerslife.plat.Plat;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.plat.pojos.own.patient.P_Patient;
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
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.third.EventUtils;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import static android.widget.LinearLayout.VERTICAL;
import static com.cheerslife.utils.api.RecyclerViewUtil.generateDividerItemDecoration;

class WindowViewHolder implements ICallEventListener, INurseEvent, IIOTEvent, INotifyEvent, ISystemEvent {
    private static final String TAG = "WindowViewHolder";
    private ClickThroughRecyclerView alertList;
    private ManagerAdapter adapter;
    private CenterAlertDialog dialog;

    WindowViewHolder(Context context, ClickThroughRecyclerView view) {
        init(context, view);
        dialog = new CenterAlertDialog(context);
    }


    private void init(Context context, ClickThroughRecyclerView view) {
        EventUtils.regist(this);
        initView(context, view);
        initAdapter();
        initListener();
    }

    private void initListener() {
        adapter.getData().setOnArraySizeChangedListener(new MonitorArrayList.OnArraySizeChangeListener() {
            @Override
            public void onSizeChanged(int size) {
                if (!hasWindowsAdded()) {
                }
            }

            @Override
            public void onListEmpty() {
                removeWindow();
            }
        });
    }

    private void removeWindow() {
        Log.e(TAG, "removeWindow: ");
    }

    private boolean hasWindowsAdded() {
        return false;
    }

    private void initView(Context context, ClickThroughRecyclerView view) {
        alertList = view;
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
        callEventAdapter.setOnItemClickListener(this::onCallItemClick);

        alertList.setAdapter(adapter);
    }

    private void onItemClicked(RecyclerView.ViewHolder holder, Object pojo) {
        View cancel = holder.itemView.findViewById(R.id.alert_cancel);
        cancel.setOnClickListener(v -> adapter.remove(pojo));
        cancel.setVisibility(cancel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private void onCallItemClick(CallEventAdapter.ViewHolder holder, CallEventEntity pojo) {
        Plat.handler.post(new Runnable() {
            @Override
            public void run() {
                P_Patient patient= Plat.getRealm().where(P_Patient.class).equalTo("BedNO",pojo.getBody().getBedNo())
                        .equalTo("OfficeID", Plat.OFFICEID).equalTo("InHosState",0)
                        /*.equalTo("isNew",true)*/.findFirst();
                if(patient!=null){
                    Bundle bundle = new Bundle();
                    bundle.putInt("patientID", patient.getUUID());
                    UIService.getInstance().postPage("PatientDetail", bundle);
                }
            }
        });

    }

    @Override
    public void onNewCallEnter(CallEventEntity event) {
        adapter.append(0, event);
        alertList.scrollToPosition(0);
//        dialog.showAlert(event);
    }

    @Override
    public void onCallRepeat(CallEventEntity event) {
        adapter.makeItemTop(event);
//        dialog.showAlert(event);
    }

    @Override
    public void onCallCancel(CallEventEntity event) {
        adapter.remove(event);
//        dialog.tryDismissAlert(event);
    }

    @Override
    public void onCallTypeChanged(CallEventEntity event) {
        adapter.update(event);
    }

    private Activity mActivity;


    @SuppressLint("ClickableViewAccessibility")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onDialogShow(DialogShowEvent dialogShowEvent) {
        Dialog dialog = dialogShowEvent.getDialog();
        alertList.setOnTouchListener((v, event) -> {
            if (dialog != null) {
                return dialog.dispatchTouchEvent(event);
            }
            return false;
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    public void onDialogDismiss(DialogDismissEvent dialogDismissEvent) {
        alertList.setOnTouchListener((v, event) -> {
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
