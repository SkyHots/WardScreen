package com.cheerslife.ui.pojos;

import android.content.Context;

import com.cheerslife.utils.api.ResourcesUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Preconditions;

/**
 * Created by rent on 15/6/3.
 */
public class PageInfo extends AbsInfo {

    @JsonProperty
    protected String animInRes;

    @JsonProperty
    protected String animOutRes;

    public IPage getPage() {
        IPage page = (IPage) getReflectObj();
        Preconditions.checkNotNull(page, "invalid PageInfo:" + clazz);

        page.setPageKey(id);
        page.setPageName(getName());
        return page;
    }

    public int getAnimInResId(Context cx) {
        return ResourcesUtils.getResId(animInRes);
    }

    public int getAnimOutResId(Context cx) {
        return ResourcesUtils.getResId(animOutRes);
    }
}
