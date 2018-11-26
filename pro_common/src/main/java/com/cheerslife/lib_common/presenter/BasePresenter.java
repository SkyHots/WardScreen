package com.cheerslife.lib_common.presenter;

/**
 * Created by fengxuchao on 2018/8/17.
 */
public abstract class BasePresenter<V extends BaseContract.View>
        implements BaseContract.Presenter {

    protected V mView;

    public BasePresenter(V view) {
        setView(view);
    }

    @SuppressWarnings("unchecked")
    private void setView(V view) {
        mView = view;
        view.setPresenter(this);
    }

    @Override
    public void onCreate() {

    }

    @Override
    public void onStart() {

    }

    @Override
    public void onResume() {

    }

    @Override
    public void onRestart() {

    }

    @Override
    public void onPause() {

    }

    @Override
    public void onStop() {

    }

    @Override
    public void onDestroy() {

    }

}
