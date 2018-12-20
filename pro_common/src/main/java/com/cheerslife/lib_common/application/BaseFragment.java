package com.cheerslife.lib_common.application;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.IdRes;
import android.support.annotation.LayoutRes;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;


import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.events.ConnectionModeChangedEvent;
import com.cheerslife.events.Event;
import com.cheerslife.services.ConnectivtyService;
import com.cheerslife.ui.pojos.IPage;
import com.cheerslife.utils.api.MemoryUtils;
import com.cheerslife.utils.third.EventUtils;


import org.greenrobot.eventbus.Subscribe;

import java.lang.ref.WeakReference;

import butterknife.Unbinder;

public abstract class BaseFragment extends Fragment implements IPage, View.OnTouchListener {
    protected static final String TAG = APPTAG.ROOTTAG.getTag() + "BaseFragment";

    public MyHandler getMyHandler() {
        return myHandler;
    }

    protected MyHandler myHandler = new MyHandler(this);

    static class MyHandler extends Handler {
        WeakReference<Fragment> mWeakReference;

        MyHandler(Fragment fragment) {
            super(Looper.getMainLooper());
            mWeakReference = new WeakReference<>(fragment);
        }
    }

    String mPageKey;

    @Override
    public String getPageKey() {
        return mPageKey;
    }

    @Override
    public void setPageKey(String pageKey) {
        mPageKey = pageKey;
    }

    String mTitle;


    @Override
    public String getPageName() {
        return mTitle;
    }

    @Override
    public void setPageName(String pageTitle) {
        this.mTitle = pageTitle;
    }

    protected Activity mActivity;

    @TargetApi(23)
    @Override
    public void onAttach(Context context) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "attach " + this + " && " + context.getClass().getName());
        }
        super.onAttach(context);
        mActivity = getActivity();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onCreate " + this);
        }
        super.onCreate(savedInstanceState);
        EventUtils.regist(this);
    }

    protected LayoutInflater mInflater;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onCreateView " + this);
        }
        mInflater = inflater;
        return inflater.inflate(getLayoutId(), container, false);
    }

    protected View mRootView;
    protected Unbinder mBinder;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onViewCreated " + this);
        }
        super.onViewCreated(view, savedInstanceState);
        mRootView = view;
        mRootView.setOnTouchListener(this);
        initWidget();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onActivityCreated " + this);
        }
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void onStart() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onStart " + this);
        }
        super.onStart();
    }

    @Override
    public void onResume() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onResume " + this);
        }
        super.onResume();
    }

    @Override
    public void onPause() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onPause " + this);
        }
        super.onPause();
    }

    @Override
    public void onStop() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onStop " + this);
        }
        super.onStop();
    }

    @Override
    public void onDestroyView() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onDestroyView " + this);
        }
        super.onDestroyView();
        if (mBinder != null)
            mBinder.unbind();
        if (mRootView != null)
            MemoryUtils.disposeView(mRootView);
    }

    @Override
    public void onDestroy() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onDestroy " + this);
        }
        super.onDestroy();
        EventUtils.unregist(this);
        myHandler = null;
    }

    @Override
    public void onDetach() {
        if (LogLevel.LOG2) {
            Log.i(TAG, "onDetach " + this + " && ");
        }
        super.onDetach();
    }

    protected abstract void initWidget();

    protected @LayoutRes
    abstract int getLayoutId();

    protected <T extends View> T find(@IdRes int id) {
        View container = getView();
        if (container == null) {
            throw new RuntimeException();
        }
        return container.findViewById(id);
    }

    @Nullable
    @Override
    public Context getContext() {
        Context context = super.getContext();
        if (context == null) {
            context = mActivity;
        }
        return context;
    }

    boolean intercept = false;

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return intercept;
    }

    @Subscribe
    public void onEvent(Event.HomePageEvent event) {
        intercept = !event.isHomePage;
    }

    @Subscribe
    public void onEvent(ConnectionModeChangedEvent event) {
        int mode = event.connectionMode;
        switch (mode) {

            case ConnectivtyService.ConnectionMode_Broken:
                onConnectionBroken();
                break;
            case ConnectivtyService.ConnectionMode_Wifi:
                onConnectedByWifi();
                break;
            case ConnectivtyService.ConnectionMode_Mobil:
                onConnectedByMobil();
                break;

            default:
                break;
        }
    }


    protected void onConnectionBroken() {
    }

    protected void onConnectedByWifi() {
    }

    protected void onConnectedByMobil() {
    }

    /*  public void clearShow(Object key) {
          FragmentUtil util = FragmentUtilManager.getUtil(key);
          util.clearFragmentStack();
          util.showFragment(this);
      }

      public void pushShow(Object key) {
          FragmentUtil util = FragmentUtilManager.getUtil(key);
          util.showFragmentByStack(this);
      }*/
    @Override
    public void onPageInActivated() {

    }

    @Override
    public void onPageActivated() {

    }

}
