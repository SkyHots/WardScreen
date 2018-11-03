package com.cheerslife.lib_common.presenter;

import android.content.Context;
import android.support.annotation.StringRes;

/**
 * Created by fengxuchao on 2018/8/17.
 */
public interface BaseContract {

    interface View<T extends Presenter> {

        void setPresenter(T presenter);

        String getString(@StringRes int id);

        Context getContext();
    }

    interface Presenter {

        void onCreate();

        void onStart();

        void onResume();

        void onPause();

        void onStop();

        void onRestart();

        void onDestroy();
    }
}
