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

    @JsonProperty
    public boolean cache;//一些常打开的二级页面建议设置true    例如 护理详情页等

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
