package com.cheerslife.ui.loader;

import android.app.Activity;
import android.content.res.Resources;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;

import com.cheerslife.services.AbsService;
import com.cheerslife.ui.R;
import com.cheerslife.ui.UI;
import com.cheerslife.ui.pojos.FormInfo;
import com.cheerslife.ui.pojos.ILayoutLoader;
import com.cheerslife.ui.pojos.IPage;
import com.cheerslife.ui.pojos.PageInfo;
import com.cheerslife.ui.service.UIService;
import com.google.common.base.Objects;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;

abstract public class AbsLoader extends AbsService implements ILayoutLoader {

    static final String TAG = UI.TAG;

    protected FragmentActivity mMain;
    protected FragmentManager mFm;
    protected Resources mResource;
    protected String loaderKey;

    @Override
    public void setKey(String key) {
        this.loaderKey = key;
    }

    @Override
    public void layout(FragmentActivity main) {
        this.mMain = main;
        this.mFm = main.getSupportFragmentManager();
        this.mResource = main.getResources();
    }

    protected String mPageKey;

    @Override
    public void onPageActivated(String pageKey) {
        this.mPageKey = pageKey;
        IPage page = UIService.getInstance().getPage(pageKey);
        if (page != null)
            page.onPageActivated();
    }

    @Override
    public void onPageInActivated(String pageKey) {
        IPage page = UIService.getInstance().getPage(pageKey);
        if (page != null)
            page.onPageInActivated();

    }

    @Override
    public String toString() {
        if (!Strings.isNullOrEmpty(loaderKey))
            return loaderKey;
        else
            return getClass().getName();
    }


    protected IPage addFragment(String pagekey, Bundle args) {
        return addFragment(R.id.main_fragment, pagekey, args);
    }

    private IPage addFragment(int containerResId,
                              String pagekey, Bundle args) {

        Preconditions.checkNotNull(pagekey);
        IPage page = UIService.getInstance().createPage(pagekey);
        Fragment frm = (Fragment) page;

        String pageKey = page.getPageKey();

        if (mFm.findFragmentByTag(pageKey) != null) {
            Log.d(TAG, String.format("page exist: %s", pageKey));
            return page;
        }

        if (args != null) {
            frm.setArguments(args);
        }

        FragmentTransaction ft = mFm.beginTransaction();
        setPageAnim(pageKey, ft);

        boolean isAdded = frm.isAdded();
        if (isAdded) {
            ft.detach(frm).add(containerResId, frm, pageKey)
                    .addToBackStack(pageKey).attach(frm)
                    .commitAllowingStateLoss();

            Log.d(TAG,
                    String.format("page added: %s", pageKey.toString()));
        } else {
            ft.add(containerResId, frm, pageKey).addToBackStack(pageKey)
                    .commitAllowingStateLoss();

            Log.d(TAG, String.format("page add: %s", pageKey.toString()));
        }
        Log.i("onViewCreated", "page" + page);
        return page;
    }

    @Override
    public void returnHome(FragmentManager frmMng, String homePageKey, FormInfo info) {

        if (UIService.getInstance().isHome())
            return;
        int count = frmMng.getBackStackEntryCount();

        // 回退至主界面，并释放其它界面
        if (count > 0) {
            FragmentTransaction ft = frmMng.beginTransaction();
            String frmTag = null;
            for (int i = count - 1; i > 0; i--) {
                frmTag = frmMng.getBackStackEntryAt(i).getName();
                if (Strings.isNullOrEmpty(frmTag))
                    continue;
                if (Objects.equal(homePageKey, frmTag))
                    continue;

                Fragment frm = frmMng.findFragmentByTag(frmTag);
                if (frm != null) {
                    ft.remove(frm);
                    UIService.getInstance().removePage(frmTag);
                }
            }
            ft.commitAllowingStateLoss();
            // 主界面不弹出，仍留在堆栈中
            frmMng.popBackStack(homePageKey, 0);
        }

//        // 若堆栈中无主界面，则清空堆栈，并加载主界面
//        if (frmMng.findFragmentByTag(homePageKey) == null) {
//            frmMng.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
//            postPage(homePageKey);
//        }

    }

    @Override
    public void popBack(FragmentManager frmMng, String currentPage, Activity main, FormInfo info) {
        int count = frmMng.getBackStackEntryCount();
        if (count > 1) {
            Log.d("fragment", String.format("page removed: %s", currentPage));

            FragmentTransaction ft = frmMng.beginTransaction();
            IPage page = UIService.getInstance().getPage(currentPage);
            if (page instanceof Fragment) {
                ft.remove((Fragment) page);
                UIService.getInstance().removePage(currentPage);
            }
            ft.commitAllowingStateLoss();
            frmMng.popBackStack();
        } else {
            if (info.canFinish)
                main.finish();
        }
    }


    private void setPageAnim(String pageKey, FragmentTransaction ft) {
        PageInfo pi = UIService.getInstance().getPageInfo(pageKey);
        int pageIn = pi.getAnimInResId(cx);
        int pageOut = pi.getAnimOutResId(cx);

        int animIn = pageIn > 0 ? pageIn : android.R.anim.fade_in;
        int animOut = pageOut > 0 ? pageOut : android.R.anim.fade_out;

        ft.setTransitionStyle(FragmentTransaction.TRANSIT_FRAGMENT_FADE);
        ft.setCustomAnimations(animIn, animOut);
    }


}
