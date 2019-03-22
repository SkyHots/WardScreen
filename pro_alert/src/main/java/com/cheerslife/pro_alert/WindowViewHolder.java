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
import com.cheerslife.pro_door.DoorPageKey;
import com.cheerslife.pro_door.page.FullScreenPage;
import com.cheerslife.ui.pojos.IPage;
import com.cheerslife.ui.service.UIService;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import static android.widget.LinearLayout.VERTICAL;
import static com.cheerslife.utils.api.RecyclerViewUtil.generateDividerItemDecoration;

class WindowViewHolder implements ICallEventListener, INurseEvent, IIOTEvent, INotifyEvent, ISystemEvent {
    private static final String TAG = "WindowViewHolder";
    private ManagerAdapter adapter;
    private CenterAlertDialog dialog;

    WindowViewHolder(Context context) {
        init(context);
        dialog = new CenterAlertDialog(context);
    }

    FullScreenPage fullScreenPage;

    private void addView() {
        if (UIService.getInstance().getPage(DoorPageKey.FullScreen) != null) {
            fullScreenPage = (FullScreenPage) UIService.getInstance().postPage(DoorPageKey.FullScreen);
            fullScreenPage.setAdapter(adapter);
        }
    }

    private void init(Context context) {
//        EventUtils.regist(this);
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
                fullScreenPage = null;
            }
        });
    }

    private void removeWindow() {
        Log.d(TAG, "removeWindow: ");
        UIService.getInstance().popBack();
    }

    private boolean hasWindowsAdded() {
        return UIService.getInstance().isCurrentPage(DoorPageKey.FullScreen);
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
    }


    @Override
    public void onNewCallEnter(CallEventEntity event) {
        adapter.append(0, event);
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


    void release() {
//        EventUtils.unregist(this);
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
