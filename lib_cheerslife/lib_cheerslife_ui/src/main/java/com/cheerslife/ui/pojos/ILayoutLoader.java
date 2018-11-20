package com.cheerslife.ui.pojos;

import android.app.Activity;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;

/**
 * Author:rent  目前根据业务先整理出 本地加载页面的相关需求，后续在扩展网络等插件化
 * date:2018/10/29
 * des:
 */
public interface ILayoutLoader {

    void setKey(String key);

    void layout(FragmentActivity main);

    IPage switchContent(String page, Bundle args);

    void onPageInActivated(String pageKey);

    void onPageActivated(String pageKey);

    void popBack(FragmentManager frmMng, String currentPage, Activity main,FormInfo info);

    void returnHome(FragmentManager frmMng, String homePageKey,FormInfo info);
}