package com.cheerslife.ui.pojos;

/**
 * Author:rent
 * date:2018/10/28
 * des:
 */
public interface IPage {

    String getPageKey();

    void setPageKey(String pageKey);

    String getPageName();

    void setPageName(String pageTitle);

    void onPageInActivated();

    void onPageActivated();



}