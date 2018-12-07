package com.cheerslife.lib_common.application;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.CallSuper;
import android.support.annotation.Nullable;

import com.cheerslife.lib_common.presenter.BaseContract;

/**
 * Created by fengxuchao on 2018/8/17.
 */
public abstract class BasePresenterActivity<T extends BaseContract.Presenter>
        extends BaseActivity implements BaseContract.View<T> {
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
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initPresenter();
        setPresenter(mPresenter);
        handler.post(() -> mPresenter.onCreate());
    }

    @CallSuper
    @Override
    protected void onStart() {
        super.onStart();
        handler.post(() -> mPresenter.onStart());
    }

    @CallSuper
    @Override
    protected void onResume() {
        super.onResume();
        handler.post(() -> mPresenter.onResume());
    }

    @CallSuper
    @Override
    protected void onPause() {
        super.onPause();
        handler.post(() -> mPresenter.onPause());
    }

    @CallSuper
    @Override
    protected void onStop() {
        super.onStop();
        handler.post(() -> mPresenter.onStop());
    }

    @CallSuper
    @Override
    protected void onRestart() {
        super.onRestart();
        handler.post(() -> mPresenter.onRestart());
    }

    @CallSuper
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.post(() -> mPresenter.onDestroy());
    }
}
