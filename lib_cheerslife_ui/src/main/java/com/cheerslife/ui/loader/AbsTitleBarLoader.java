package com.cheerslife.ui.loader;

import android.os.Bundle;

import com.cheerslife.ui.pojos.IPage;

/**
 * Author:rent  带有标题栏的加载器
 * date:2018/10/29
 * des:
 */
public class AbsTitleBarLoader extends AbsLoader {


    @Override
    public IPage switchContent(String pageKey, Bundle args) {
        return addFragment(pageKey, args);
    }


}