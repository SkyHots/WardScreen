package com.cheerslife.tv.pro_message.page;

import android.arch.lifecycle.ViewModelProviders;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.support.annotation.DimenRes;
import android.support.annotation.IdRes;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.cheerslife.lib_common.application.HeadPage;
import com.cheerslife.plat.pojos.own.message.P_IOTMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NotifyMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_NurseMessagePojo;
import com.cheerslife.plat.pojos.own.message.P_SystemMessagePojo;
import com.cheerslife.tv.pro_message.FixLinearLayoutManager;
import com.cheerslife.tv.pro_message.R;
import com.cheerslife.tv.pro_message.R2;
import com.cheerslife.tv.pro_message.adapter.IOTMessageAdapter;
import com.cheerslife.tv.pro_message.adapter.NotifyMessageAdapter;
import com.cheerslife.tv.pro_message.adapter.NurseMessageAdapter;
import com.cheerslife.tv.pro_message.adapter.SystemMessageAdapter;
import com.cheerslife.tv.pro_message.viewmodel.MessageViewModel;
import com.google.common.collect.Lists;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import io.realm.RealmResults;

import static android.widget.LinearLayout.SHOW_DIVIDER_MIDDLE;
import static android.widget.LinearLayout.VERTICAL;
import static com.cheerslife.utils.api.RecyclerViewUtil.generateDividerItemDecoration;

public class MessagePage extends HeadPage {

    @BindView(R2.id.nurse_news_list)
    RecyclerView nurseNewsList;
    @BindView(R2.id.iot_rist_list)
    RecyclerView iotRistList;
    @BindView(R2.id.notices_list)
    RecyclerView noticesList;
    @BindView(R2.id.system_news_list)
    RecyclerView systemNewsList;
    @BindView(R2.id.message_page_root)
    LinearLayout messagePageRoot;
    Unbinder unbinder;

    public NurseMessageAdapter nurseMessageAdapter;
    public IOTMessageAdapter iotMessageAdapter;
    public NotifyMessageAdapter notifyMessageAdapter;
    public SystemMessageAdapter systemMessageAdapter;

    @Override
    protected int getLayoutId() {
        return R.layout.msg_message_page;
    }

    @Override
    protected void initWidget() {
        initViewModel();
        initDefaultwidget();
        setTransparentDivider(R.id.message_page_root, R.dimen.dimen_15_px);
        initNurseMessageList();
        initIOTMessageList();
        initNotifyMessageList();
        initSystemMessageList();
    }

    List<P_IOTMessagePojo> iotMessagePojos = Lists.newArrayList();

    private void initIOTMessageList() {
        iotRistList.setLayoutManager(new FixLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        GradientDrawable drawable = (GradientDrawable) getResources().getDrawable(R.drawable.msg_transparent_drawable);
        int offset = getResources().getDimensionPixelOffset(R.dimen.dimen_5_px);
        drawable.setSize(offset, offset);
        iotRistList.addItemDecoration(generateDividerItemDecoration(getContext(), VERTICAL, drawable));
        iotMessageAdapter = new IOTMessageAdapter(iotMessagePojos);
        iotRistList.setAdapter(iotMessageAdapter);
    }

    List<P_NurseMessagePojo> nurseMessagePojos = Lists.newArrayList();

    private void initNurseMessageList() {
        nurseNewsList.setLayoutManager(new FixLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        GradientDrawable drawable = (GradientDrawable) getResources().getDrawable(R.drawable.msg_transparent_drawable);
        int offset = getResources().getDimensionPixelOffset(R.dimen.dimen_5_px);
        drawable.setSize(offset, offset);
        nurseNewsList.addItemDecoration(generateDividerItemDecoration(getContext(), VERTICAL, drawable));
        nurseMessageAdapter = new NurseMessageAdapter(nurseMessagePojos);
        nurseNewsList.setAdapter(nurseMessageAdapter);
    }

    List<P_NotifyMessagePojo> notifyMessagePojos = Lists.newArrayList();

    private void initNotifyMessageList() {
        noticesList.setLayoutManager(new FixLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        GradientDrawable drawable = (GradientDrawable) getResources().getDrawable(R.drawable.msg_transparent_drawable);
        int offset = getResources().getDimensionPixelOffset(R.dimen.dimen_5_px);
        drawable.setSize(offset, offset);
        noticesList.addItemDecoration(generateDividerItemDecoration(getContext(), VERTICAL, drawable));
        notifyMessageAdapter = new NotifyMessageAdapter(notifyMessagePojos);
        noticesList.setAdapter(notifyMessageAdapter);

    }

    List<P_SystemMessagePojo> systemMessagePojos = Lists.newArrayList();

    private void initSystemMessageList() {
        systemNewsList.setLayoutManager(new FixLinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        GradientDrawable drawable = (GradientDrawable) getResources().getDrawable(R.drawable.msg_transparent_drawable);
        int offset = getResources().getDimensionPixelOffset(R.dimen.dimen_5_px);
        drawable.setSize(offset, offset);
        systemNewsList.addItemDecoration(generateDividerItemDecoration(getContext(), VERTICAL, drawable));
        systemMessageAdapter = new SystemMessageAdapter(systemMessagePojos);
        systemNewsList.setAdapter(systemMessageAdapter);

    }

    private void initViewModel() {
        if (getActivity() == null) {
            Log.w(TAG, "initViewModel: the activity is null");
            return;
        }
        MessageViewModel messageViewModel = ViewModelProviders.of(getActivity()).get(MessageViewModel.class);
        messageViewModel.nurseMessageData.observe(this, pojos -> {
            nurseMessagePojos.clear();
            if (pojos != null && pojos.size() > 0)
                nurseMessagePojos.addAll(pojos);
            nurseMessageAdapter.notifyDataSetChanged();
        });
        messageViewModel.iotMessageData.observe(this, pojos -> {
            iotMessagePojos.clear();
            if (pojos != null && pojos.size() > 0)
                iotMessagePojos.addAll(pojos);
            iotMessageAdapter.notifyDataSetChanged();
        });
        messageViewModel.notifyMessageData.observe(this, pojos -> {
            notifyMessagePojos.clear();
            if (pojos != null && pojos.size() > 0)
                notifyMessagePojos.addAll(pojos);
            notifyMessageAdapter.notifyDataSetChanged();
        });
        messageViewModel.systemMessageData.observe(this, pojos -> {
            systemMessagePojos.clear();
            if (pojos != null && pojos.size() > 0)
                systemMessagePojos.addAll(pojos);
            systemMessageAdapter.notifyDataSetChanged();
        });
    }

    private void setTransparentDivider(@IdRes int layoutId, @DimenRes int dimenId) {
        LinearLayout container = find(layoutId);
        int divider = getResources().getDimensionPixelOffset(dimenId);
        GradientDrawable drawable = (GradientDrawable) getResources().getDrawable(R.drawable.msg_transparent_drawable);
        drawable.setSize(divider, divider);
        container.setDividerDrawable(drawable);
        container.setShowDividers(SHOW_DIVIDER_MIDDLE);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // TODO: inflate a fragment view
        View rootView = super.onCreateView(inflater, container, savedInstanceState);
        unbinder = ButterKnife.bind(this, rootView);
        return rootView;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }
}
