package com.cheerslife.ui.pojos;


public interface IPage {

    String getPageKey();

    void setPageKey(String pageKey);

    String getPageName();

    void setPageName(String pageTitle);

    void onPageInActivated();

    void onPageActivated();

    void removeObserves();


}