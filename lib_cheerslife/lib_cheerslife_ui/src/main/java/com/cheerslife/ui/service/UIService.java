package com.cheerslife.ui.service;


import android.annotation.SuppressLint;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.util.Preconditions;

import com.cheerslife.APPTAG;
import com.cheerslife.LogLevel;
import com.cheerslife.services.AbsService;
import com.cheerslife.ui.FormManager;
import com.cheerslife.ui.pojos.FormInfo;
import com.cheerslife.ui.pojos.ILayoutLoader;
import com.cheerslife.ui.pojos.IPage;
import com.cheerslife.ui.pojos.MenuInfo;
import com.cheerslife.ui.pojos.PageInfo;
import com.cheerslife.ui.pojos.UIConfig;
import com.cheerslife.utils.StringUtils;
import com.cheerslife.utils.VLog;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Author:rent
 * date:2018/10/29
 * des:
 */
public class UIService extends AbsService {
    private static final String TAG = APPTAG.ROOTTAG + UIService.class.getSimpleName();
    private static UIService instance = new UIService();

    synchronized public static UIService getInstance() {
        return instance;
    }

    private UIConfig mConfig;
    private Map<String, IPage> pageMap;
    private Map<String, FormManager> formMap;
    private String topFormKey;

    private UIService() {
        pageMap = Maps.newHashMap();
        formMap = Maps.newHashMap();
    }

    @SuppressLint("RestrictedApi")
    public void loadConfig(String content) {

        if (mConfig != null)
            return;
        mConfig = UIConfig.loadConfig(content);
        Preconditions.checkNotNull(mConfig, "UIConfig is null");
    }

    public FormManager getTop() {
        return getFormManager(topFormKey);
    }

    public FormManager getFormManager(String formKey) {
        FormManager fm = formMap.get(formKey);
        return fm;
    }

    public ILayoutLoader getLoader() {
        return getTop().getLoader();
    }

    public ILayoutLoader getLoader(String formKey) {
        return getFormManager(formKey).getLoader();
    }

    public boolean isHome() {
        return getTop().isHome();
    }

    public boolean isCurrentPage(String pageKey) {
        return Objects.equal(getTop().getCurrentPageKey(), pageKey);
    }

    public void attachActivity(String formKey, FragmentActivity main) {
        attachActivity(formKey, main, null);
    }

    public void attachActivity(String formKey, FragmentActivity main,
                               String pageKey) {
        if (Strings.isNullOrEmpty(formKey))
            return;

        FormInfo fi = getFormInfo(formKey);
        if (fi == null)
            return;
        FormManager fm = new FormManager(fi);
        fm.attachActivity(main, pageKey);


        formMap.put(formKey, fm);
        setTopActivity(formKey);
    }

    public void detachActivity(String formKey) {
        if (Strings.isNullOrEmpty(formKey))
            return;

        FormManager fm = getFormManager(formKey);
        if (fm != null) {
            fm.detachActivity();
        }
        formMap.remove(formKey);
    }

    public void setTopActivity(String formKey) {
        if (Strings.isNullOrEmpty(formKey))
            return;

        topFormKey = formKey;
    }

    public IPage postPage(String pageKey) {
        return postPage(pageKey, null);
    }

    public IPage postPage(String pageKey, Bundle args) {
        if (StringUtils.isBlank(pageKey) || pageKey.equalsIgnoreCase(getTop().getCurrentPageKey()))
            return null;
       return getTop().postPage(pageKey, args);
    }

    public UIService popBack() {
        getTop().popBack();
        return this;
    }

    public UIService returnHome() {
        getTop().returnHome();
        return this;
    }


    @SuppressLint("RestrictedApi")
    public IPage createPage(String pageKey) {

        PageInfo pi = getPageInfo(pageKey);

        IPage page = null;
        try {
            if (pageMap.containsKey(pageKey))
                page = pageMap.get(pageKey);
            if (page == null) {
                page = pi.getPage();
                pageMap.put(pageKey, page);
            }
            if (LogLevel.LOG2) {
                StringBuilder stringBuilder = new StringBuilder("pagemap发生改变添加：" + pageKey + ",当前  ");
                for (String pa : pageMap.keySet()) {
                    stringBuilder.append(pa + "  ");
                }
                VLog.i(TAG, stringBuilder.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Preconditions.checkNotNull(page, "invalid page:" + pageKey);
        return page;
    }

    public IPage getPage(String pageKey) {
        return pageMap.get(pageKey);
    }


    public void removePage(String pageKey) {
        if (!getPageInfo(pageKey).cache){
            pageMap.remove(pageKey);
            if (LogLevel.LOG2) {
                StringBuilder stringBuilder = new StringBuilder("pagemap发生改变删除：" + pageKey + ",当前  ");
                for (String pa : pageMap.keySet()) {
                    stringBuilder.append(pa + "  ");
                }
                VLog.i(TAG, stringBuilder.toString());
            }
        }
    }


    @SuppressLint("RestrictedApi")
    public PageInfo getPageInfo(String pageKey) {
        PageInfo pi = mConfig.getPageInfo(pageKey);
        Preconditions.checkNotNull(pi, "invalid pageKey:" + pageKey);
        return pi;
    }


    @SuppressLint("RestrictedApi")
    private FormInfo getFormInfo(String formKey) {
        if (mConfig == null)
            return null;
        FormInfo fi = mConfig.getFormInfo(formKey);
        Preconditions.checkNotNull(fi, "invalid formKey:" + formKey);
        return fi;
    }

}