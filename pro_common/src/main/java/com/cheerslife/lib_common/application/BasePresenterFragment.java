package com.cheerslife.lib_common.application;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.CallSuper;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cheerslife.lib_common.presenter.BaseContract;

public abstract class BasePresenterFragment<T extends BaseContract.Presenter>
        extends BaseFragment implements BaseContract.View<T> {
    protected T mPresenter;

    private Handler handler = new Handler(Looper.getMainLooper());

    protected abstract T initPresenter();

    public void setPresenter(T presenter) {
        mPresenter = presenter;
    }

    public T getPresenter() {
        return mPresenter;
    }

    @CallSuper
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPresenter();
        setPresenter(mPresenter);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);
        handler.post(() -> mPresenter.onCreate());
        return view;
    }

    @CallSuper
    @Override
    public void onStart() {
        super.onStart();
        handler.post(() -> mPresenter.onStart());
    }

    @CallSuper
    @Override
    public void onResume() {
        super.onResume();
        handler.post(() -> mPresenter.onResume());
    }

    @CallSuper
    @Override
    public void onPause() {
        super.onPause();
        handler.post(() -> mPresenter.onPause());
        mPresenter.onPause();
    }

    @CallSuper
    @Override
    public void onStop() {
        super.onStop();
        handler.post(() -> mPresenter.onStop());
    }


    @CallSuper
    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.post(() -> mPresenter.onDestroy());
    }
}
