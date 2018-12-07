package com.cheerslife.ui.pojos;

import com.cheerslife.pojos.IJsonPojo;
import com.cheerslife.ui.loader.AbsLoader;
import com.cheerslife.utils.VLog;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;

/**
 * Created by rent on 15/6/3.
 */
public class FormInfo implements IJsonPojo {

    @JsonProperty("id")
    public String id;

    @JsonProperty("homePage")
    public String homePageKey;

    @JsonProperty("loader")
    protected String loaderImp;

    @JsonProperty("canFinish")
    public boolean canFinish;

    ILayoutLoader loader = null;

    public ILayoutLoader getLoader() {

        if (loader == null) {

            Preconditions.checkState(!Strings.isNullOrEmpty(loaderImp),
                    "loaderImp is null");

            try {
                Class<?> c = Class.forName(loaderImp);
                loader = (ILayoutLoader) c.newInstance();
                if (loader instanceof AbsLoader) {
                    ((AbsLoader) loader).setKey(id);
                }
            } catch (Exception e) {
                VLog.e(e != null ? e.getMessage() : "loader is null");
            }
        }

        Preconditions.checkNotNull(loader, "loader is null");
        return loader;
    }
}
