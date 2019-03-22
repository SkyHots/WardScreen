package com.cheerslife.ui;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentManager.OnBackStackChangedListener;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;

import com.cheerslife.events.Event;
import com.cheerslife.ui.loader.AbsLoader;
import com.cheerslife.ui.pojos.FormInfo;
import com.cheerslife.ui.pojos.ILayoutLoader;
import com.cheerslife.ui.pojos.IPage;
import com.cheerslife.ui.service.UIService;
import com.cheerslife.utils.third.EventUtils;
import com.google.common.base.Objects;
import com.google.common.base.Strings;

import java.lang.reflect.Field;

public class FormManager {

    private ILayoutLoader loader;
    private FragmentActivity main;
    private FragmentManager frmMng;
    private boolean isShownMenu;
    private FormInfo formInfo;
    private String mCurPageKey;

    public FormManager(FormInfo info) {
        formInfo = info;
        loader = info.getLoader();
    }

    public FragmentActivity getActivity() {
        return main;
    }

    public ILayoutLoader getLoader() {
        return loader;
    }

    public String getFormKey() {
        return formInfo.id;
    }

    public String getHomePageKey() {
        return formInfo.homePageKey;
    }

    public String getCurrentPageKey() {
        return mCurPageKey;
    }

    public IPage getCurrentPage() {
        return UIService.getInstance().getPage(mCurPageKey);
    }

    public boolean isHome() {
        return isHomePage(mCurPageKey);
    }

    public boolean isHomePage(String pageKey) {
        return formInfo.homePageKey.equals(pageKey);
    }


    public void attachActivity(FragmentActivity main, String firstPageKey) {

        this.main = main;
        frmMng = this.main.getSupportFragmentManager();

        int backStackCount = frmMng.getBackStackEntryCount();
        for (int i = 0; i < backStackCount; i++) {
            frmMng.popBackStackImmediate();
        }

        frmMng.removeOnBackStackChangedListener(backStackListener);
        frmMng.addOnBackStackChangedListener(backStackListener);

        Log.i("app", "stack count of page:" + frmMng.getBackStackEntryCount());

        if (loader instanceof AbsLoader) {
            ((AbsLoader) loader).init(main);
        }

        loader.layout(main);

        postPage(formInfo.homePageKey, null);
        if (!Strings.isNullOrEmpty(firstPageKey)) {
            postPage(firstPageKey, null);
        }

    }

    public void detachActivity() {

    }

    synchronized public void postPage(String pageKey) {
        postPage(pageKey, null);
    }

    synchronized public IPage postPage(String pageKey, Bundle args) {
        return loader.switchContent(pageKey, args);
    }


    synchronized public void returnHome() {
        loader.returnHome(frmMng, formInfo.homePageKey, formInfo);
    }


    synchronized public void popBack() {
        loader.popBack(frmMng, mCurPageKey, main, formInfo);
    }


    private OnBackStackChangedListener backStackListener = new OnBackStackChangedListener() {

        @Override
        public void onBackStackChanged() {
            onFragmentChanged();
        }
    };

    private void onFragmentChanged() {

        int count = frmMng.getBackStackEntryCount();
        Log.d("fragment", String.format("page count: %s", count));

        if (count == 0)
            return;

        String pageKey = frmMng.getBackStackEntryAt(count - 1).getName();
        Log.d("fragment", String.format("page current: %s", pageKey));

        loader.onPageInActivated(mCurPageKey);
        mCurPageKey = pageKey;
        loader.onPageActivated(mCurPageKey);
        try {
            Class clz = Class.forName("com.cheerslife.plat.Plat");
            Field field = clz.getDeclaredField("IsSecondPage");
            field.setAccessible(true);
            field.set(clz, !"HomePage".equals(pageKey));
        } catch (ClassNotFoundException e) {
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        } finally {
            EventUtils.postEvent(new Event.HomePageEvent("HomePage".equals(pageKey)));
        }

    }
}
